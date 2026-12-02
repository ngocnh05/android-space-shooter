package com.example.spaceshooter;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {
    private final ActivityResultLauncher<String> permission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), ok -> {
                String message = ok ? "Đã bật thông báo kết quả" :
                        "Bạn vẫn chơi được khi tắt thông báo";
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            });

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        UiUtil.applyInsets(findViewById(R.id.root));
        GameNotification.createChannel(this);
        findViewById(R.id.btnPlay).setOnClickListener(v -> {
            Intent game = new Intent(this, GameActivity.class);
            startActivity(game);
        });
        findViewById(R.id.btnGuide).setOnClickListener(v ->
                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("Cách chơi")
                        .setMessage("Kéo trái/phải. Bấm BẮN. Phá 10 tàu địch để thắng. " +
                                "Va chạm hoặc để lọt tàu: mất 1 mạng. Có 3 mạng.")
                        .setPositiveButton("Đã hiểu", null).show());
        findViewById(R.id.btnNotify).setOnClickListener(v -> enableNotifications());
    }

    private void enableNotifications() {
        if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            permission.launch(Manifest.permission.POST_NOTIFICATIONS);
        } else {
            String message = androidx.core.app.NotificationManagerCompat.from(this)
                    .areNotificationsEnabled() ? "Thông báo đã được bật" :
                    "Thông báo bị tắt trong cài đặt hệ thống";
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        }
    }
}
