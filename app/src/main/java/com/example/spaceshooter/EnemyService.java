package com.example.spaceshooter;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

public class EnemyService extends Service {
    public static final String ACTION_SPAWN = "com.example.spaceshooter.SPAWN";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final IBinder binder = new Binder();
    private final Runnable spawn = new Runnable() {
        @Override public void run() {
            sendBroadcast(new Intent(ACTION_SPAWN).setPackage(getPackageName()));
            handler.postDelayed(this, 900);
        }
    };
    @Override public void onCreate() {
        super.onCreate(); handler.post(spawn);
    }
    @Override public IBinder onBind(Intent intent) { return binder; }
    @Override public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
