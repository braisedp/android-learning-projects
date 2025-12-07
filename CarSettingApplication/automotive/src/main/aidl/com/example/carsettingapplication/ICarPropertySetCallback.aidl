// ICarPropertySetCallback.aidl
package com.example.carsettingapplication;

// Declare any non-default types here with import statements

interface ICarPropertySetCallback {
    oneway void setStatus(boolean success);
}