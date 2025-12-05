package com.example.carsettingapplication.controller;

import android.content.Context;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.preference.Preference;

import com.example.carsettingapplication.R;
import com.example.carsettingapplication.fragment.BluetoothPairAvailableDevicesFragment;
import com.example.carsettingapplication.fragment.BluetoothPairNewDeviceFragment;
import com.example.carsettingapplication.fragment.BluetoothSettingFragment;

public class CarBluetoothPairNewDevicePreferenceController {

    Context mContext;

    FragmentManager mFragmentManager;

    Handler mUiHandler;

    private final Preference.OnPreferenceClickListener mOnPreferenceClickListener = preference -> {
        Fragment pairingFragment = null;
        String tag = BluetoothPairNewDeviceFragment.class.getName();
        FragmentTransaction transaction = mFragmentManager.beginTransaction();
        if((pairingFragment = mFragmentManager.findFragmentByTag(tag)) == null){
            pairingFragment = new BluetoothPairNewDeviceFragment();
        }
        final Fragment fragmentToRender = pairingFragment;
        return mUiHandler.post(()->{
            transaction.replace(R.id.setting_fragment_container, fragmentToRender)
                    .addToBackStack(tag)
                    .commit();
        });
    };

    public CarBluetoothPairNewDevicePreferenceController(Context context, Preference preference) {
        if(context == null) return;
        mContext = context;
        mFragmentManager = ((AppCompatActivity) context).getSupportFragmentManager();
        mUiHandler = new Handler(context.getMainLooper());
        preference.setOnPreferenceClickListener(mOnPreferenceClickListener);
    }
}
