package com.example.ethiopiadestinations;

import android.app.Application;

public class AppController extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Fire up preference references globally
        UserSession.init(this);
    }
}