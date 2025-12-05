package com.example.carsettingapplication.fragment;

import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceFragmentCompat;

import com.example.carsettingapplication.R;
import com.example.carsettingapplication.controller.CarVolumeSettingPreferenceController;

public class AudioSettingFragment extends PreferenceFragmentCompat {

    private CarVolumeSettingPreferenceController controller;

    @Override
    public void onCreatePreferences(@Nullable Bundle savedInstanceState, @Nullable String rootKey) {
        setPreferencesFromResource(R.xml.audio_setting, rootKey);

        controller = new CarVolumeSettingPreferenceController(getContext());

        PreferenceCategory preferenceGroup =  findPreference("volume");

        controller.updateState(preferenceGroup);
    }
}
