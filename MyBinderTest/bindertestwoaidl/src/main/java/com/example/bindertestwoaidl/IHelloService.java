package com.example.bindertestwoaidl;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;

public interface IHelloService extends IInterface {
    public String sayHello();

    public static final int  TRANACTION_hello = 1;
}
