package com.example.carsettingapplication;

import android.app.Application;
import android.bluetooth.BluetoothManager;
import android.car.Car;
import android.car.CarOccupantZoneManager;
import android.car.CarOccupantZoneManager.OccupantZoneInfo;
import android.car.hardware.property.CarPropertyManager;
import android.car.media.CarAudioManager;

import com.example.carsettingapplication.utils.Watcher;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class CarSettingApplication extends Application {

    private CarAudioManager mCarAudioManager;

    private CarOccupantZoneManager mCarOccupantZoneManager;

    private BluetoothManager mBluetoothManager;

    private CarPropertyManager mCarPropertyManager;

    private final Object mCarAudioManagerLock = new Object();

    private final Object mInfoLock = new Object();

    private final Object mBluetoothLock = new Object();

    private final Object mCarPropertyMangerLock = new Object();

    private Integer mAudioZoneId;

    private Integer mOccupantZoneType;

    private Executor mThreadPool;

    public List<Watcher> getMenuClickWatchers() {
        return mMenuClickWatchers;
    }

    private final List<Watcher> mMenuClickWatchers = new LinkedList<>();

    public void registerButtonClickWatcher(Watcher watcher){
        mMenuClickWatchers.add(watcher);
    }

    private final Car.CarServiceLifecycleListener mCarServiceLifecycleListener = (car, ready) ->{
        if(! ready){
            mCarOccupantZoneManager = null;
            synchronized (mCarAudioManagerLock){
                mCarAudioManager = null;
            }
            synchronized (mBluetoothLock){
                mBluetoothManager = null;
            }
            synchronized (mCarPropertyMangerLock){
                mCarPropertyManager = null;
            }
            return;
        }
        mCarOccupantZoneManager
                = (CarOccupantZoneManager) car.getCarManager(Car.CAR_OCCUPANT_ZONE_SERVICE);
        synchronized (mCarAudioManagerLock){
            mCarAudioManager = (CarAudioManager) car.getCarManager(Car.AUDIO_SERVICE);
        }
        synchronized (mInfoLock){
            updateZoneInfoLocked();
        }
        synchronized (mBluetoothLock){
            mBluetoothManager = getSystemService(BluetoothManager.class);
        }
        synchronized (mCarPropertyMangerLock){
            mCarPropertyManager = (CarPropertyManager) car.getCarManager(Car.PROPERTY_SERVICE);
        }
    };


    public CarAudioManager getCarAudioManager() {
        return mCarAudioManager;
    }

    public int getMyAudioZoneId() {
        return mAudioZoneId;
    }

    public int getMyOccupantZoneType(){
        return mOccupantZoneType;
    }

    public BluetoothManager getBluetoothManager() {
        return mBluetoothManager;
    }

    public CarPropertyManager getCarPropertyManger(){
        return mCarPropertyManager;
    }

    public Executor getExecutor(){
        return mThreadPool;
    }


    private void updateZoneInfoLocked(){
        if(mCarOccupantZoneManager == null)
            return;
        OccupantZoneInfo occupantZoneInfo = mCarOccupantZoneManager.getMyOccupantZone();
        if(occupantZoneInfo != null){
            mOccupantZoneType = occupantZoneInfo.occupantType;
            mAudioZoneId = occupantZoneInfo.zoneId;
        }
    }



    @Override
    public void onCreate() {
        super.onCreate();
        Car.createCar(this, null,
                Car.CAR_WAIT_TIMEOUT_WAIT_FOREVER, mCarServiceLifecycleListener);
        mThreadPool = new ThreadPoolExecutor(8, 16
                , 1000, TimeUnit.MILLISECONDS, new ArrayBlockingQueue<>(10));
    }

}
