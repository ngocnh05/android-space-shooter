package com.example.spaceshooter;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.app.TaskStackBuilder;
import androidx.core.content.ContextCompat;

public final class GameNotification {
    private static final String CHANNEL = "game_result";
    private GameNotification() { }
    public static void createChannel(Context c) {
        NotificationChannel channel = new NotificationChannel(CHANNEL,
                "Kết quả Space Shooter", NotificationManager.IMPORTANCE_DEFAULT);
        c.getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }
    public static void showResult(Context c, boolean won, int score, String reason) {
        createChannel(c);
        if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(c, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) return;
        NotificationManagerCompat manager = NotificationManagerCompat.from(c);
        if (!manager.areNotificationsEnabled()) return;
        Intent result = new Intent(c, ResultActivity.class);
        result.putExtra("won", won).putExtra("score", score).putExtra("reason", reason);
        PendingIntent open = TaskStackBuilder.create(c)
                .addNextIntentWithParentStack(result)
                .getPendingIntent(10, PendingIntent.FLAG_UPDATE_CURRENT |
                        PendingIntent.FLAG_IMMUTABLE);
        NotificationCompat.Builder message = new NotificationCompat.Builder(c, CHANNEL)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(won ? "Bạn đã phá đủ 10 vật thể!" : "Space Shooter: kết thúc lượt chơi")
                .setContentText("Điểm " + score + "/100. Chạm để xem kết quả.")
                .setContentIntent(open).setAutoCancel(true);
        try { manager.notify(10, message.build()); }
        catch (SecurityException ignored) { /* Quyen co the vua bi thu hoi. */ }
    }
}
