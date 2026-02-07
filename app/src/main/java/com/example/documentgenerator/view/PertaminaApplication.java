package com.example.documentgenerator.view;

import android.app.Application;
import android.content.SharedPreferences;

import com.example.documentgenerator.utils.AppFactory;
import com.example.documentgenerator.utils.PertaminaFactory;

public class PertaminaApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        try {
            SharedPreferences prefs = getSharedPreferences("my_pref", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.clear().apply();
            PertaminaFactory.setInstance(new AppFactory(getApplicationContext()).start());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected void onApplicationInitialized() {
        //application can be run here
    }

}
