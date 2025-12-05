package com.example.carsettingapplication.fragment;

import android.Manifest;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresPermission;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceGroup;

import com.example.carsettingapplication.CarSettingApplication;
import com.example.carsettingapplication.R;
import com.example.carsettingapplication.controller.CarBluetoothAvailableDevicesPreferenceController;
import com.example.carsettingapplication.controller.CarBluetoothPairNewDevicePreferenceController;
import com.example.carsettingapplication.utils.Watcher;

public class BluetoothPairAvailableDevicesFragment extends PreferenceFragmentCompat {

    private CarBluetoothAvailableDevicesPreferenceController mAvailableDevicesController;

    private Preference mDeviceNamePreference;

    private PreferenceGroup mAvailableDevicesPreferenceGroup;

    private final Watcher menuButtonClickWatcher = new Watcher() {

        private int ttl  = 1;
        @Override
        public void notified() {
            getActivity().getSupportFragmentManager().popBackStack();
            ttl = 0;
        }

        public int getTTL(){
            return ttl;
        }
    };
   @RequiresPermission(allOf = {Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN})
    @Override
    public void onCreatePreferences(@Nullable Bundle savedInstanceState, @Nullable String rootKey) {
        setPreferencesFromResource(R.xml.bluetooth_pair_new_devices, rootKey);
        mDeviceNamePreference = getPreferenceManager().findPreference("bluetooth_device_name");
        mAvailableDevicesPreferenceGroup = getPreferenceManager().findPreference("bluetooth_available_devices");
        mAvailableDevicesController = new CarBluetoothAvailableDevicesPreferenceController(getActivity(), mAvailableDevicesPreferenceGroup);
        mAvailableDevicesController.updateState(mDeviceNamePreference);
       ((CarSettingApplication)getContext().getApplicationContext()).registerButtonClickWatcher(menuButtonClickWatcher);
    }

}
