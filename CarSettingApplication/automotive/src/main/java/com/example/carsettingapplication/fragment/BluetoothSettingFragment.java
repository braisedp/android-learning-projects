package com.example.carsettingapplication.fragment;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreference;

import com.example.carsettingapplication.R;
import com.example.carsettingapplication.controller.CarBluetoothPairNewDevicePreferenceController;
import com.example.carsettingapplication.controller.CarBluetoothSwitchPreferenceController;

public class BluetoothSettingFragment extends PreferenceFragmentCompat {

    private SwitchPreference mBlueToothSwitchPreference;

    private Preference mPairNewDevicePreference;

    private CarBluetoothSwitchPreferenceController mSwitchController;

    private CarBluetoothPairNewDevicePreferenceController mPairController;
    @Override
    public void onCreatePreferences(@Nullable Bundle savedInstanceState, @Nullable String rootKey) {
        setPreferencesFromResource(R.xml.bluetooth_setting, rootKey);
        mBlueToothSwitchPreference = getPreferenceManager().findPreference("bluetooth");
        mPairNewDevicePreference = getPreferenceManager().findPreference("pair");
        mSwitchController = new CarBluetoothSwitchPreferenceController(getActivity()
                , mBlueToothSwitchPreference);
        mPairController = new CarBluetoothPairNewDevicePreferenceController( getActivity()
                , mPairNewDevicePreference);
    }

}
