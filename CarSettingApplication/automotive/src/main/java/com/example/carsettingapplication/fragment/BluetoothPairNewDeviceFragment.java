package com.example.carsettingapplication.fragment;

import android.app.ActionBar;
import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;

import com.example.carsettingapplication.R;

public class BluetoothPairNewDeviceFragment extends Fragment {

    Toolbar mToolbar;

    AppCompatActivity mFather;


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bluetooth_pair_layout, container,false);
        AppCompatActivity activity = (AppCompatActivity) getActivity();
        mFather = activity;
        if(activity == null) throw  new IllegalStateException("no activity");
        mToolbar = view.findViewById(R.id.bluetooth_pairing_toolbar);
        activity.setSupportActionBar(mToolbar);
        activity.getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getChildFragmentManager().beginTransaction()
                .add(R.id.bluetooth_available_devices_container, new BluetoothPairAvailableDevicesFragment())
                .commit();
        return view;
    }
}