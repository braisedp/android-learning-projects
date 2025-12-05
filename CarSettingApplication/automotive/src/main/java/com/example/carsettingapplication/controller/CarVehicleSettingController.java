package com.example.carsettingapplication.controller;

import android.car.VehicleAreaDoor;
import android.car.VehiclePropertyIds;
import android.car.hardware.CarPropertyValue;
import android.car.hardware.property.CarPropertyManager;
import android.content.Context;
import android.util.Log;
import android.widget.Switch;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresPermission;
import androidx.preference.Preference;
import androidx.preference.SwitchPreference;

import com.example.carsettingapplication.CarSettingApplication;
import com.example.carsettingapplication.utils.Watcher;

import java.util.List;
import java.util.concurrent.Executor;

public class CarVehicleSettingController {

    private static final String LOG_TAG = CarVehicleSettingController.class.getName();

    CarPropertyManager mCarPropertyManager;

    private Executor mExecutor;


    private final CarPropertyManager.CarPropertyEventCallback mAutoLockCallBack = new CarPropertyManager.CarPropertyEventCallback() {

        private static final float AUTO_LOCK_SPEED_THRESHOLD = 10.0f;
        @Override
        public void onChangeEvent(CarPropertyValue carPropertyValue) {
            if(carPropertyValue.getPropertyId() == VehiclePropertyIds.PERF_VEHICLE_SPEED){
                if(AUTO_LOCK_SPEED_THRESHOLD < (Float)carPropertyValue.getValue()){
                    mExecutor.execute(()->{
                        mCarPropertyManager.setProperty(Boolean.class, VehiclePropertyIds.DOOR_LOCK, VehicleAreaDoor.DOOR_HOOD, true);
                        mCarPropertyManager.setProperty(Boolean.class, VehiclePropertyIds.DOOR_LOCK, VehicleAreaDoor.DOOR_REAR, true);
                    });
                }
            }
        }



        @Override
        public void onErrorEvent(int i, int i1) {
            Log.e(LOG_TAG, "error property id" + i);
        }
    };


    private final CarPropertyManager.CarPropertyEventCallback mParkUnlockCallback = new CarPropertyManager.CarPropertyEventCallback() {
        @Override
        @RequiresPermission("android.car.permission.CONTROL_CAR_DOORS")
        public void onChangeEvent(CarPropertyValue carPropertyValue) {
            if(carPropertyValue.getPropertyId() == VehiclePropertyIds.PARKING_BRAKE_ON){
                mExecutor.execute(()->{
                    mCarPropertyManager.setProperty(Boolean.class, VehiclePropertyIds.DOOR_LOCK, VehicleAreaDoor.DOOR_HOOD, false);
                    mCarPropertyManager.setProperty(Boolean.class, VehiclePropertyIds.DOOR_LOCK, VehicleAreaDoor.DOOR_REAR, false);
                });
            }
        }

        @Override
        public void onErrorEvent(int i, int i1) {
            Log.e(LOG_TAG, "error property id" + i);
        }
    };

    private final Preference.OnPreferenceChangeListener mAutoLockListener = new Preference.OnPreferenceChangeListener() {
        @Override
        @RequiresPermission("anroid.car.permission.CONTROL_CAR_DOORS")
        public boolean onPreferenceChange(@NonNull Preference preference, Object newValue) {
            boolean flag = (Boolean) newValue;
            if(flag) mCarPropertyManager.registerCallback(mAutoLockCallBack, VehiclePropertyIds.PERF_VEHICLE_SPEED, CarPropertyManager.SENSOR_RATE_NORMAL);
            else mCarPropertyManager.unregisterCallback(mAutoLockCallBack);
            return true;
        }
    };

    private final Preference.OnPreferenceChangeListener mParkUnlockListener = new Preference.OnPreferenceChangeListener() {
        @Override
        public boolean onPreferenceChange(@NonNull Preference preference, Object newValue) {
            boolean flag = (Boolean) newValue;
            if(flag) mCarPropertyManager.registerCallback(mParkUnlockCallback, VehiclePropertyIds.PARKING_BRAKE_ON, CarPropertyManager.SENSOR_RATE_ONCHANGE);
            else mCarPropertyManager.unregisterCallback(mParkUnlockCallback);
            return true;
        }
    };

    public CarVehicleSettingController(Context context, SwitchPreference autoLock, SwitchPreference parkUnlock) {
        mCarPropertyManager = ((CarSettingApplication) context.getApplicationContext()).getCarPropertyManger();
        mExecutor = ((CarSettingApplication) context.getApplicationContext()).getExecutor();
        autoLock.setOnPreferenceChangeListener(mAutoLockListener);
        parkUnlock.setOnPreferenceChangeListener(mParkUnlockListener);
    }
}
