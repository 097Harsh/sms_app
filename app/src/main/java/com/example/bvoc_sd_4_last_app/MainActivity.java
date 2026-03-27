package com.example.bvoc_sd_4_last_app;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    TextView sensorText;
    SensorManager sensorManager;
    Sensor rotationSensor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sensorText = findViewById(R.id.sensorText);
        Button dialogBtn = findViewById(R.id.dialogBtn);
        Button smsBtn = findViewById(R.id.smsBtn);

        // Sensor Setup
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ORIENTATION);

        // Register context menu
        registerForContextMenu(sensorText);

        // Alert Dialog Button
        dialogBtn.setOnClickListener(v -> showAlertDialog());

        if (checkSelfPermission(android.Manifest.permission.RECEIVE_SMS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{
                    android.Manifest.permission.RECEIVE_SMS,
                    android.Manifest.permission.READ_SMS
            }, 100);
        }

        // SMS Button
        smsBtn.setOnClickListener(v -> sendSMS());



    }

    // -------- OPTIONS MENU --------
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add("Settings");
        menu.add("About");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getTitle().equals("About")) {
            showCustomDialog();
        }
        return true;
    }

    // -------- CONTEXT MENU --------
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        menu.add("Change Text");
        menu.add("Reset");
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        if (item.getTitle().equals("Change Text")) {
            sensorText.setText("Text Changed!");
        }
        return true;
    }

    // -------- ALERT DIALOG --------
    private void showAlertDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Alert")
                .setMessage("This is Alert Dialog")
                .setPositiveButton("OK", null)
                .setNegativeButton("Cancel", null)
                .show();
    }

    // -------- CUSTOM DIALOG --------
    private void showCustomDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.custom_dialog);
        dialog.show();
    }

    // -------- SENSOR (PITCH, ROLL, YAW) --------
    @Override
    public void onSensorChanged(SensorEvent event) {
        float yaw = event.values[0];
        float pitch = event.values[1];
        float roll = event.values[2];

        sensorText.setText("Yaw: " + yaw + "\nPitch: " + pitch + "\nRoll: " + roll);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    protected void onResume() {
        super.onResume();
        sensorManager.registerListener(this, rotationSensor, SensorManager.SENSOR_DELAY_NORMAL);
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    // -------- SMS SEND --------
    private void sendSMS() {
        // ✅ Check permission BEFORE sending
        if (checkSelfPermission(android.Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {

            // Request permission
            requestPermissions(new String[]{
                    android.Manifest.permission.SEND_SMS
            }, 1);

            return; // ⛔ STOP here (VERY IMPORTANT)
        }

        try {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage("8888888888", null, "Hello from App", null, null);

            Toast.makeText(this, "SMS Sent", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "SMS Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
