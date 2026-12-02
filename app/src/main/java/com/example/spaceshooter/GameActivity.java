package com.example.spaceshooter;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class GameActivity extends AppCompatActivity {
    private ShooterView game;
    private boolean registered, bindRequested, finished;
    private final BroadcastReceiver spawns = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent intent) {
            if (EnemyService.ACTION_SPAWN.equals(intent.getAction())) game.spawnEnemy();
        }
    };
    private final ServiceConnection connection = new ServiceConnection() {
        @Override public void onServiceConnected(ComponentName name, IBinder binder) { }
        @Override public void onServiceDisconnected(ComponentName name) { }
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_game);
        UiUtil.applyInsets(findViewById(R.id.root));
        game = findViewById(R.id.shooterView);
        game.setListener((won, score) -> finishGame(won, score));
    }
    private void finishGame(boolean won, int score) {
        if (finished) return;
        finished = true;
        game.pause();
        String reason = won ? "Đã phá đủ 10 vật thể" : "Đã hết 3 mạng";
        GameNotification.showResult(this, won, score, reason);
        Intent result = new Intent(this, ResultActivity.class);
        result.putExtra("won", won).putExtra("score", score).putExtra("reason", reason);
        startActivity(result); finish();
    }
    @Override protected void onStart() {
        super.onStart();
        if (finished) return;
        ContextCompat.registerReceiver(this, spawns,
                new IntentFilter(EnemyService.ACTION_SPAWN),
                ContextCompat.RECEIVER_NOT_EXPORTED);
        registered = true;
        game.resume();
        bindRequested = bindService(new Intent(this, EnemyService.class),
                connection, Context.BIND_AUTO_CREATE);
    }
    @Override protected void onStop() {
        game.pause();
        if (registered) { unregisterReceiver(spawns); registered = false; }
        if (bindRequested) { unbindService(connection); bindRequested = false; }
        super.onStop();
    }
}
