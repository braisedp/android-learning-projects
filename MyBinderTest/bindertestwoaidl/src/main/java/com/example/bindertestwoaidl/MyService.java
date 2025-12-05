package com.example.bindertestwoaidl;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class MyService extends Service  implements IHelloService{

    Binder mBinder = new Stub();

    class Stub extends Binder{

        @Override
        protected boolean onTransact(int code, @NonNull Parcel data, @Nullable Parcel reply, int flags) throws RemoteException {
            switch (code){
                case TRANACTION_hello:
                    String res = sayHello();
                    reply.writeString(res);
            }
            return true;
        }
    }

    @Override
    public IBinder asBinder() {
        return mBinder;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return mBinder;
    }

    @Override
    public String sayHello() {
        return "hello";
    }
}
