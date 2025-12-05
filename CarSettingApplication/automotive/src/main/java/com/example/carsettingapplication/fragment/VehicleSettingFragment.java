package com.example.carsettingapplication.fragment;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreference;

import com.example.carsettingapplication.R;
import com.example.carsettingapplication.controller.CarVehicleSettingController;

public class VehicleSettingFragment extends PreferenceFragmentCompat {

    CarVehicleSettingController mCarVehicleSettingController;

    @Override
    public void onCreatePreferences(@Nullable Bundle savedInstanceState, @Nullable String rootKey) {
        setPreferencesFromResource(R.xml.vehicle_setting, rootKey);
        SwitchPreference autoLockPreference = getPreferenceManager().findPreference("auto_lock");
        SwitchPreference parkUnlockPreference = getPreferenceManager().findPreference("park_unlock");
        mCarVehicleSettingController = new CarVehicleSettingController(this.getActivity(), autoLockPreference, parkUnlockPreference);
    }
}
