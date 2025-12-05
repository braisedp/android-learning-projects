package com.example.mybindertest;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;

public class MyService extends Service {

    private final HelloService.Stub mBinder = new HelloService.Stub() {

        @Override
        public String sayHello() throws RemoteException {
            return "hello";
        }
    };

    @Override
    public IBinder onBind(Intent intent) {
        return mBinder;
    }
}