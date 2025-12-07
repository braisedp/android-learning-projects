package com.example.carsettingapplication.controller;

import android.car.VehiclePropertyIds;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.preference.Preference;
import androidx.preference.SwitchPreference;

import com.example.carsettingapplication.CarSettingApplication;
import com.example.carsettingapplication.ICarPropertySetCallback;
import com.example.carsettingapplication.ICarPropertySetService;
import com.example.carsettingapplication.service.CarPropertySetService;

import java.util.List;
import java.util.concurrent.Executor;

public class CarVehicleSettingController {

    private static final String LOG_TAG = CarVehicleSettingController.class.getName();


    private Executor mExecutor;

    private ICarPropertySetService mService;

    private List<ICarPropertySetCallback> mCallbacks;

    private SwitchPreference mHvacOff;

    private SwitchPreference mHvacAc;

    ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mService = ICarPropertySetService.Stub.asInterface(service);
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            mService = null;
        }
    };

    private final Preference.OnPreferenceChangeListener mHvacOffListener = new Preference.OnPreferenceChangeListener() {
        @Override
        public boolean onPreferenceChange(@NonNull Preference preference, Object newValue) {
            boolean flag = (Boolean) newValue;
            ICarPropertySetCallback callback = new ICarPropertySetCallback.Stub(){

                @Override
                public void setStatus(boolean success) throws RemoteException {
                    mHvacOff.setChecked(success);
                    synchronized (mCallbacks){
                        mCallbacks.remove(this);
                    }
                }
            };
            try {
                mService.setBooleanCarProperty(VehiclePropertyIds.HVAC_POWER_ON, 1, flag, callback);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
            synchronized (mCallbacks){
                mCallbacks.add(callback);
            }
            return true;
        }
    };

    private final Preference.OnPreferenceChangeListener mHvacAcListener = new Preference.OnPreferenceChangeListener() {
        @Override
        public boolean onPreferenceChange(@NonNull Preference preference, Object newValue) {
            boolean flag = (Boolean) newValue;
            ICarPropertySetCallback callback = new ICarPropertySetCallback.Stub(){

                @Override
                public void setStatus(boolean success) throws RemoteException {
                    mHvacOff.setChecked(success);
                    synchronized (mCallbacks){
                        mCallbacks.remove(this);
                    }
                }
            };
            try {
                mService.setBooleanCarProperty(VehiclePropertyIds.HVAC_AC_ON, 1, flag, callback);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
            synchronized (mCallbacks){
                mCallbacks.add(callback);
            }
            return true;
        }
    };

    public CarVehicleSettingController(Context context, SwitchPreference hvacOff, SwitchPreference hvacAc) {
        mExecutor = ((CarSettingApplication) context.getApplicationContext()).getExecutor();
        hvacOff.setOnPreferenceChangeListener(mHvacOffListener);
        hvacAc.setOnPreferenceChangeListener(mHvacAcListener);
        mHvacOff = hvacOff;
        mHvacAc = hvacAc;
        Intent intent = new Intent(context, CarPropertySetService.class);
        context.bindService(intent, connection, Context.BIND_AUTO_CREATE);
    }
}
