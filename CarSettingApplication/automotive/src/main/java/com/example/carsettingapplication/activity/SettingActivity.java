package com.example.carsettingapplication.activity;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.carsettingapplication.R;
import com.example.carsettingapplication.controller.CarSettingMenuController;

public class SettingActivity extends AppCompatActivity {

    CarSettingMenuController controller;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        this.setContentView(R.layout.setting_layout);
        controller = new CarSettingMenuController(this);
        LinearLayout layout = findViewById(R.id.button_container);
        controller.updateState(layout);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item){
        switch (item.getItemId()){
            case android.R.id.home:{
                if(getSupportFragmentManager().getBackStackEntryCount() > 0)
                    getSupportFragmentManager().popBackStack();
                else finish();
            }
        }
        return super.onOptionsItemSelected(item);
    }


}
