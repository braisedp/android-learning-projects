// ICarPropertySetService.aidl
package com.example.carsettingapplication;

import com.example.carsettingapplication.ICarPropertySetCallback;
// Declare any non-default types here with import statements

interface ICarPropertySetService {
   oneway void setBooleanCarProperty(in int carProperty, in int area, in boolean want, ICarPropertySetCallback callback);
   oneway void setIntegerCarProperty(in int carProperty, in int area, in int want, ICarPropertySetCallback callback);
}