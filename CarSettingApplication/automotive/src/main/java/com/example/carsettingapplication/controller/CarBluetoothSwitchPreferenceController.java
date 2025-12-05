package com.example.carsettingapplication.controller;

import static androidx.activity.result.ActivityResultCallerKt.registerForActivityResult;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothManager;
import android.car.hardware.property.CarPropertyManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Handler;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.preference.Preference;
import androidx.preference.SwitchPreference;

import com.example.carsettingapplication.CarSettingApplication;

public class CarBluetoothSwitchPreferenceController {
    private SwitchPreference mBluetoothSwitchPreference;

    private Context mApplicationContext;

    private BluetoothAdapter mBluetoothAdapter;

    private BluetoothManager mBluetoothManager;

    private Activity mSettingActivity;

    private Handler mUiHandler;

    private final BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if(BluetoothAdapter.ACTION_STATE_CHANGED.equals(intent.getAction())){
                final int state = intent.getExtras().getInt(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);
                if(state == BluetoothAdapter.STATE_ON && !mBluetoothSwitchPreference.isChecked()){
                    mUiHandler.post(()->{
                        mBluetoothSwitchPreference.setChecked(true);
                    });
                }
                if(state == BluetoothAdapter.STATE_OFF && mBluetoothSwitchPreference.isChecked()){
                    mUiHandler.post(()->{
                        mBluetoothSwitchPreference.setChecked(false);
                    });
                }
            }
        }
    };

    private Preference.OnPreferenceChangeListener onPreferenceChangeListener = new Preference.OnPreferenceChangeListener() {
        @Override
        public boolean onPreferenceChange(@NonNull Preference preference, Object newValue) {
            boolean on = Boolean.parseBoolean(newValue.toString());

            if(on && !mBluetoothAdapter.isEnabled())
                if (ActivityCompat.checkSelfPermission(mApplicationContext, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(mSettingActivity,
                            new String[]{Manifest.permission.BLUETOOTH_CONNECT},0);
                }mBluetoothAdapter.enable();
//            if(!on && mBluetoothAdapter.isEnabled()){
//                mBluetoothAdapter.disable();
//            }
            return true;
        }
    };

    public CarBluetoothSwitchPreferenceController(Context context, SwitchPreference bluetoothSwitchPreference){
        mBluetoothSwitchPreference = bluetoothSwitchPreference;
        mApplicationContext = context.getApplicationContext();
        mSettingActivity = (Activity) context;
        mBluetoothManager = ((CarSettingApplication) context.getApplicationContext()).getBluetoothManager();
        mBluetoothAdapter = mBluetoothManager.getAdapter();
        mUiHandler = new Handler(context.getMainLooper());
        bluetoothSwitchPreference.setOnPreferenceChangeListener(onPreferenceChangeListener);
        context.registerReceiver(mBroadcastReceiver, new IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED));
    }
}
