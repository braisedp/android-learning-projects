package com.example.carsettingapplication.fragment;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreference;

import com.example.carsettingapplication.R;
import com.example.carsettingapplication.controller.CarVehicleSettingController;

import java.util.Objects;

public class VehicleSettingFragment extends PreferenceFragmentCompat {

    CarVehicleSettingController mCarVehicleSettingController;

    @Override
    public void onCreatePreferences(@Nullable Bundle savedInstanceState, @Nullable String rootKey) {
        setPreferencesFromResource(R.xml.vehicle_setting, rootKey);
        SwitchPreference hvacOffPreference = getPreferenceManager().findPreference("hvac_off");
        SwitchPreference hvacAcPreference = getPreferenceManager().findPreference("hvac_ac");
        mCarVehicleSettingController = new CarVehicleSettingController(this.requireActivity(),
                                                                        hvacOffPreference,
                                                                        hvacAcPreference);
    }
}
