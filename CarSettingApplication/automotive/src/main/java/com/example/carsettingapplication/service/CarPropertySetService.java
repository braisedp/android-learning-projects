package com.example.carsettingapplication.service;

import android.app.Service;
import android.car.VehiclePropertyType;
import android.car.hardware.CarPropertyValue;
import android.car.hardware.property.CarPropertyManager;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;

import androidx.annotation.Nullable;

import com.example.carsettingapplication.CarSettingApplication;
import com.example.carsettingapplication.ICarPropertySetCallback;
import com.example.carsettingapplication.ICarPropertySetService;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

public class CarPropertySetService extends Service {


    private final static int CALL_BACK_FAIL = 1;

    private CarPropertyManager mCarPropertyManager;

    private HashMap<Integer, List<PropertySetRequest>> mRequests;

    private static class PropertySetRequest{
        ICarPropertySetCallback callback;
        Object want;

        int propertyId;

        int areaId;
    }

    private Handler mHandler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            ICarPropertySetCallback callback = (ICarPropertySetCallback) msg.obj;
            try {
                callback.setStatus(false);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        }
    };
    private final CarPropertyManager.CarPropertyEventCallback mCallback = new CarPropertyManager.CarPropertyEventCallback() {
        @Override
        public void onChangeEvent(CarPropertyValue carPropertyValue) {
            synchronized (mRequests) {
                List<PropertySetRequest> requests = mRequests.get(carPropertyValue.getPropertyId());
                if (requests != null) {
                    for (PropertySetRequest request : requests) {
                        ICarPropertySetCallback callback = request.callback;
                        boolean shouldRemove = false;
                        if ((carPropertyValue.getPropertyId() & VehiclePropertyType.BOOLEAN)
                                == VehiclePropertyType.BOOLEAN) {
                            boolean want = (boolean) request.want;
                            shouldRemove = ((boolean) carPropertyValue.getValue()) == want;
                            mCarPropertyManager.setBooleanProperty(carPropertyValue.getPropertyId(), request.areaId, !want);
                        } else if ((carPropertyValue.getPropertyId() & VehiclePropertyType.INT32)
                                == VehiclePropertyType.INT32) {
                            int want = (int) request.want;
                            shouldRemove = ((int) carPropertyValue.getValue()) == want;
                            mCarPropertyManager.setIntProperty(carPropertyValue.getPropertyId(), request.areaId, 0);
                        }
                        if (shouldRemove) {
                            mHandler.removeMessages(CALL_BACK_FAIL, callback);
                        }
                    }
                }
            }
        }

        @Override
        public void onErrorEvent(int i, int i1) {
            return;
        }
    };
    private final ICarPropertySetService mService = new ICarPropertySetService.Stub() {
        @Override
        public void setBooleanCarProperty(int carProperty,int area, boolean want, ICarPropertySetCallback callback) throws RemoteException {
            setCarProperty(carProperty, area, want, callback);
        }

        @Override
        public void setIntegerCarProperty(int carProperty, int area, int want, ICarPropertySetCallback callback) throws RemoteException {
            setCarProperty(carProperty, area, want, callback);
        }

        public <T> void setCarProperty(int carProperty, int area, T want, ICarPropertySetCallback callback) {
            Message msg = Message.obtain(mHandler, CALL_BACK_FAIL);
            msg.obj = callback;
            PropertySetRequest request = new PropertySetRequest();
            request.want = want;
            request.propertyId = carProperty;
            request.callback = callback;
            request.areaId = area;
            synchronized (mRequests) {
                if (mRequests.get(callback) == null) {
                    mRequests.put(carProperty, new LinkedList<>());
                }
                mRequests.get(carProperty).add(request);
            }
            mHandler.sendMessageDelayed(msg, 3000);
            mCarPropertyManager.registerCallback(mCallback, carProperty, 0);
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        mCarPropertyManager = ((CarSettingApplication) getApplicationContext()).getCarPropertyManger();
        mRequests = new HashMap<>();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return mService.asBinder();
    }

}
