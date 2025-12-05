package com.example.carsettingapplication.controller;

import android.Manifest;
import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresPermission;
import androidx.preference.Preference;
import androidx.preference.PreferenceGroup;
import com.example.carsettingapplication.CarSettingApplication;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;

public class CarBluetoothAvailableDevicesPreferenceController {

    private static final String LOG_TAG = CarBluetoothAvailableDevicesPreferenceController.class.getName();

    private Context mContext;

    private BluetoothAdapter mBluetoothAdapter;

    private final Map<BluetoothDevice, Preference> mAvailableDevices = new ConcurrentHashMap<>();

    List<BluetoothDevice> mDevices = new ArrayList<>();

    private final Executor mExecutor;

    private final Handler mUiHandler;

    private PreferenceGroup mPreferenceGroup;

    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {

        @Override
        public void onReceive(Context context, Intent intent) {
            mExecutor.execute(new Runnable() {
                @Override
                public void run() {
                    if(intent.getAction() == null) return;
                    switch (intent.getAction()){
                        case BluetoothDevice.ACTION_FOUND:{
                            BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE,
                                    BluetoothDevice.class);
                            mDevices.add(device);
                        }
                    }
                }
            });
        }
    };

    @SuppressLint("MissingPermission")
    private void generatePreference(BluetoothDevice device){
        Preference preference = new Preference(mContext);
        preference.setTitle(device.getName());
        preference.getExtras().putParcelable("device", device);
        preference.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
            @Override
            public boolean onPreferenceClick(@NonNull Preference preference) {
                BluetoothDevice bluetoothDevice = preference.getExtras()
                        .getParcelable("device",BluetoothDevice.class);
                if(bluetoothDevice != null)
                    bluetoothDevice.createBond();
                return true;
            }
        });
        mAvailableDevices.put(device, preference);
    }

    @SuppressLint("MissingPermission")
    public CarBluetoothAvailableDevicesPreferenceController(Context context, PreferenceGroup preferenceGroup) {
        mContext = context;
        mPreferenceGroup = preferenceGroup;
        mExecutor = ((CarSettingApplication)context.getApplicationContext()).getExecutor();
        mBluetoothAdapter = ((CarSettingApplication)context.getApplicationContext())
                .getBluetoothManager()
                .getAdapter();
        mUiHandler = new Handler(context.getMainLooper());
        context.registerReceiver(mReceiver, new IntentFilter(BluetoothDevice.ACTION_FOUND));
        mExecutor.execute(()->{
            while(true){
                mAvailableDevices.clear();
                mDevices.clear();
                mBluetoothAdapter.startDiscovery();
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    Log.e(LOG_TAG, e.getMessage());
                }
                mBluetoothAdapter.cancelDiscovery();
                updatePreferenceGroup();
            }
        });
    }

    private void updatePreferenceGroup() {
        for(BluetoothDevice device: mDevices)
            generatePreference(device);
        mUiHandler.post(()->{
            mPreferenceGroup.removeAll();
            for (Preference preference : mAvailableDevices.values()){
                mPreferenceGroup.addPreference(preference);
            }
        });
    }


    public void updateState(Preference preference) {
        if(mBluetoothAdapter == null) return;
        @SuppressLint("MissingPermission")
        String deviceName= mBluetoothAdapter.getName();
        preference.setSummary(deviceName);
    }
}
