package com.example.deentrack;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.hardware.GeomagneticField;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.List;
import java.util.Locale;

public class QiblaActivity extends AppCompatActivity
        implements SensorEventListener {

    private static final double KAABA_LAT = 21.4225;
    private static final double KAABA_LON = 39.8262;

    private TextView tvQiblaBearing, tvQiblaStatus;
    private CompassDialView compassView;

    private SensorManager sensorManager;
    private Sensor rotationSensor;
    private LocationManager locationManager;

    private double qiblaBearing = 0;
    private double latitude = 0;
    private double longitude = 0;

    private float deviceHeading = 0;
    private float declination = 0;

    private boolean locationFound = false;

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> {
                        boolean granted =
                                Boolean.TRUE.equals(result.get(
                                        Manifest.permission.ACCESS_FINE_LOCATION))
                                        || Boolean.TRUE.equals(result.get(
                                        Manifest.permission.ACCESS_COARSE_LOCATION));

                        if (granted) {
                            getDeviceLocation();
                        } else {
                            tvQiblaStatus.setText(
                                    "Location permission is required to find Qibla."
                            );
                        }
                    }
            );

    private final LocationListener locationListener = new LocationListener() {
        @Override
        public void onLocationChanged(Location location) {
            updateQiblaLocation(location);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qibla);

        tvQiblaBearing = findViewById(R.id.tvQiblaBearing);
        tvQiblaStatus = findViewById(R.id.tvQiblaStatus);

        FrameLayout compassContainer =
                findViewById(R.id.compassContainer);

        compassView = new CompassDialView(this);
        compassContainer.addView(
                compassView,
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                )
        );

        sensorManager =
                (SensorManager) getSystemService(Context.SENSOR_SERVICE);

        rotationSensor = sensorManager.getDefaultSensor(
                Sensor.TYPE_ROTATION_VECTOR
        );

        locationManager =
                (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        Button btnUpdateLocation =
                findViewById(R.id.btnQiblaLocation);

        btnUpdateLocation.setOnClickListener(v -> checkLocationPermission());

        if (rotationSensor == null) {
            tvQiblaStatus.setText(
                    "This device does not have a supported compass sensor."
            );
        } else {
            checkLocationPermission();
        }
    }

    private void checkLocationPermission() {
        boolean fineGranted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;

        boolean coarseGranted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;

        if (fineGranted || coarseGranted) {
            getDeviceLocation();
        } else {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    private void getDeviceLocation() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        try {
            List<String> providers =
                    locationManager.getProviders(true);

            Location bestLocation = null;

            for (String provider : providers) {
                Location location =
                        locationManager.getLastKnownLocation(provider);

                if (location != null &&
                        (bestLocation == null ||
                                location.getAccuracy() < bestLocation.getAccuracy())) {
                    bestLocation = location;
                }

                locationManager.requestLocationUpdates(
                        provider,
                        5000,
                        10,
                        locationListener
                );
            }

            if (bestLocation != null) {
                updateQiblaLocation(bestLocation);
            } else {
                tvQiblaStatus.setText(
                        "Finding your location. Please wait or move outdoors."
                );
            }

        } catch (SecurityException e) {
            tvQiblaStatus.setText(
                    "Location permission is required."
            );
        } catch (Exception e) {
            tvQiblaStatus.setText(
                    "Unable to get location. Turn on GPS and try again."
            );
        }
    }

    private void updateQiblaLocation(Location location) {
        latitude = location.getLatitude();
        longitude = location.getLongitude();

        locationFound = true;

        qiblaBearing = calculateQiblaBearing(latitude, longitude);

        GeomagneticField field = new GeomagneticField(
                (float) latitude,
                (float) longitude,
                (float) location.getAltitude(),
                System.currentTimeMillis()
        );

        declination = field.getDeclination();

        tvQiblaBearing.setText(
                String.format(
                        Locale.getDefault(),
                        "Qibla Bearing: %.1f°",
                        qiblaBearing
                )
        );

        tvQiblaStatus.setText(
                String.format(
                        Locale.getDefault(),
                        "Location: %.3f°, %.3f°",
                        latitude,
                        longitude
                )
        );

        updateCompass();
    }

    private double calculateQiblaBearing(double lat, double lon) {
        double lat1 = Math.toRadians(lat);
        double lat2 = Math.toRadians(KAABA_LAT);
        double deltaLon = Math.toRadians(KAABA_LON - lon);

        double y = Math.sin(deltaLon);
        double x = Math.cos(lat1) * Math.tan(lat2)
                - Math.sin(lat1) * Math.cos(deltaLon);

        double bearing = Math.toDegrees(Math.atan2(y, x));

        return (bearing + 360) % 360;
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (rotationSensor != null) {
            sensorManager.registerListener(
                    this,
                    rotationSensor,
                    SensorManager.SENSOR_DELAY_UI
            );
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        sensorManager.unregisterListener(this);

        if (locationManager != null) {
            locationManager.removeUpdates(locationListener);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ROTATION_VECTOR) {

            float[] rotationMatrix = new float[9];
            float[] orientation = new float[3];
            float[] adjustedMatrix = new float[9];

            SensorManager.getRotationMatrixFromVector(
                    rotationMatrix,
                    event.values
            );

            int displayRotation =
                    getWindowManager().getDefaultDisplay().getRotation();

            switch (displayRotation) {
                case android.view.Surface.ROTATION_90:
                    SensorManager.remapCoordinateSystem(
                            rotationMatrix,
                            SensorManager.AXIS_Y,
                            SensorManager.AXIS_MINUS_X,
                            adjustedMatrix
                    );
                    break;

                case android.view.Surface.ROTATION_180:
                    SensorManager.remapCoordinateSystem(
                            rotationMatrix,
                            SensorManager.AXIS_MINUS_X,
                            SensorManager.AXIS_MINUS_Y,
                            adjustedMatrix
                    );
                    break;

                case android.view.Surface.ROTATION_270:
                    SensorManager.remapCoordinateSystem(
                            rotationMatrix,
                            SensorManager.AXIS_MINUS_Y,
                            SensorManager.AXIS_X,
                            adjustedMatrix
                    );
                    break;

                default:
                    System.arraycopy(
                            rotationMatrix,
                            0,
                            adjustedMatrix,
                            0,
                            rotationMatrix.length
                    );
                    break;
            }

            SensorManager.getOrientation(
                    adjustedMatrix,
                    orientation
            );

            deviceHeading = (float) Math.toDegrees(orientation[0]);

            updateCompass();
        }
    }

    private void updateCompass() {
        if (!locationFound || compassView == null) {
            return;
        }

        float trueHeading = normalize(
                deviceHeading + declination
        );

        float relativeDirection = normalize(
                (float) qiblaBearing - trueHeading
        );

        compassView.setQiblaDirection(relativeDirection);
    }

    private float normalize(float angle) {
        return (angle % 360 + 360) % 360;
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Sensor accuracy callback
    }

    @Override
    protected void onDestroy() {
        if (locationManager != null) {
            locationManager.removeUpdates(locationListener);
        }

        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }

        super.onDestroy();
    }

    // Custom compass drawing view

    private static class CompassDialView extends View {

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float qiblaDirection = 0;

        CompassDialView(Context context) {
            super(context);
        }

        void setQiblaDirection(float direction) {
            qiblaDirection = direction;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            float centerX = getWidth() / 2f;
            float centerY = getHeight() / 2f;
            float radius = Math.min(centerX, centerY) - 18;

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.rgb(248, 246, 240));
            canvas.drawCircle(centerX, centerY, radius, paint);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(5);
            paint.setColor(Color.rgb(177, 138, 59));
            canvas.drawCircle(centerX, centerY, radius, paint);

            paint.setStrokeWidth(1.5f);
            paint.setColor(Color.rgb(20, 36, 58));

            for (int i = 0; i < 360; i += 10) {
                canvas.save();
                canvas.rotate(i, centerX, centerY);

                float start = radius - 12;
                float end = (i % 30 == 0) ? radius - 28 : radius - 20;

                canvas.drawLine(
                        centerX,
                        centerY - start,
                        centerX,
                        centerY - end,
                        paint
                );

                canvas.restore();
            }

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.rgb(20, 36, 58));
            paint.setTextSize(22);
            paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("N", centerX, centerY - radius + 48, paint);

            canvas.save();
            canvas.rotate(qiblaDirection, centerX, centerY);

            paint.setColor(Color.rgb(177, 138, 59));
            paint.setStyle(Paint.Style.FILL);

            Path arrow = new Path();
            arrow.moveTo(centerX, centerY - radius + 55);
            arrow.lineTo(centerX - 15, centerY + 12);
            arrow.lineTo(centerX, centerY + 2);
            arrow.lineTo(centerX + 15, centerY + 12);
            arrow.close();

            canvas.drawPath(arrow, paint);

            paint.setColor(Color.rgb(20, 36, 58));
            canvas.drawCircle(centerX, centerY, 9, paint);

            canvas.restore();

            paint.setColor(Color.rgb(20, 36, 58));
            paint.setTextSize(13);
            paint.setTextAlign(Paint.Align.CENTER);

            canvas.drawText(
                    "Keep phone flat",
                    centerX,
                    centerY + radius - 22,
                    paint
            );
        }
    }
}
