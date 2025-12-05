package com.example.bindertestwoaidl;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;
import android.util.Log;
import android.widget.TextView;

import androidx.annotation.Nullable;

public class ClientActivity extends Activity {

    TextView text;

    class MyServiceConnection implements ServiceConnection{

        IHelloService helloService;

        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            helloService = new IHelloService() {

                @Override
                public String sayHello() {
                    Parcel data = Parcel.obtain();
                    Parcel reply = Parcel.obtain();
                    String res = "no hello";
                    try{
                        service.transact(TRANACTION_hello,data,reply,0);
                        res = reply.readString();
                    } catch (RemoteException e) {
                        throw new RuntimeException(e);
                    }finally {
                        data.recycle();
                        reply.recycle();
                    }
                    return res;
                }

                @Override
                public IBinder asBinder() {
                    return service;
                }
            };

            Log.d("com.example.bindertestwoaidl",helloService.sayHello());
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            helloService = null;
        }
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.setContentView(R.layout.client_activity);
        Intent intent = new Intent(getBaseContext(),MyService.class);
        this.bindService(intent, new MyServiceConnection(),BIND_AUTO_CREATE);
    }
}
