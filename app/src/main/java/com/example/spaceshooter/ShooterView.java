package com.example.spaceshooter;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;
import java.util.Random;
public class ShooterView extends View {
    public interface Listener { void onFinished(boolean won, int score); }
    private Listener listener;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Bitmap playerImage, enemyImage, backgroundImage;
    private final ArrayList<RectF> bullets = new ArrayList<>();
    private final ArrayList<RectF> enemies = new ArrayList<>();
    private final Random random = new Random();
    private float playerX = 300;
    private int score = 0, lives = 3;
    private boolean running = false, ended = false;
    private long lastFrame, lastShot;
    public ShooterView(Context c, AttributeSet attrs) {
        super(c, attrs);
        paint.setFilterBitmap(true);
        playerImage = BitmapFactory.decodeResource(getResources(), R.drawable.player_ship);
        enemyImage = BitmapFactory.decodeResource(getResources(), R.drawable.enemy_ship);
        backgroundImage = BitmapFactory.decodeResource(getResources(), R.drawable.bg_space);
    }
    public void setListener(Listener value) { listener = value; }
    public void resume() {
        if (running || ended) return;
        running = true; lastFrame = SystemClock.uptimeMillis();
        post(frame);
    }
    public void pause() { running = false; removeCallbacks(frame); }
    private final Runnable frame = new Runnable() {
        @Override public void run() {
            if (!running) return;
            long now = SystemClock.uptimeMillis();
            float dt = Math.min((now - lastFrame) / 1000f, 0.05f);
            lastFrame = now;
            update(dt); invalidate();
            if (running) postDelayed(this, 16);
        }
    };
    public void fire() {
        long now = SystemClock.uptimeMillis();
        if (!running || ended || now - lastShot < 180 || bullets.size() >= 30) return;
        lastShot = now;
        bullets.add(new RectF(playerX - 5, 800, playerX + 5, 824));
    }
    public void spawnEnemy() {
        if (!running || ended || enemies.size() >= 12) return;
        float x = 30 + random.nextInt(541);
        enemies.add(new RectF(x - 24, -48, x + 24, 0));
    }
    private void update(float dt) {
        fire();
        for (int b = bullets.size() - 1; b >= 0; b--) {
            RectF bullet = bullets.get(b); bullet.offset(0, -750 * dt);
            if (bullet.bottom < 0) bullets.remove(b);
        }
        RectF player = new RectF(playerX - 38, 815, playerX + 38, 872);
        for (int e = enemies.size() - 1; e >= 0; e--) {
            RectF enemy = enemies.get(e); enemy.offset(0, 150 * dt);
            boolean hit = false;
            for (int b = bullets.size() - 1; b >= 0; b--) {
                if (RectF.intersects(enemy, bullets.get(b))) {
                    bullets.remove(b); enemies.remove(e);
                    score += 10; hit = true; break;
                }
            }
            if (score >= 100) { end(true); return; }
            if (hit) continue;
            if (RectF.intersects(enemy, player) || enemy.top > 900) {
                enemies.remove(e); lives--;
                if (lives <= 0) { end(false); return; }
            }
        }
    }
    private void end(boolean won) {
        if (ended) return;
        ended = true; pause();
        if (listener != null) listener.onFinished(won, score);
    }
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (getWidth() == 0 || getHeight() == 0) return;
        canvas.save(); canvas.scale(getWidth() / 600f, getHeight() / 900f);
        canvas.drawBitmap(backgroundImage, null, new RectF(0, 0, 600, 900), paint);
        paint.setColor(Color.rgb(140, 165, 208));
        for (int i = 0; i < 50; i++)
            canvas.drawCircle((i * 73) % 600, (i * 127) % 900, 2, paint);
        paint.setTextSize(28); paint.setColor(Color.WHITE);
        canvas.drawText("Điểm: " + score + "/100    Mạng: " + lives + "/3", 18, 40, paint);
        paint.setColor(Color.YELLOW);
        for (RectF bullet : bullets) canvas.drawRect(bullet, paint);
        for (RectF enemy : enemies) canvas.drawBitmap(enemyImage, null, enemy, paint);
        RectF shipRect = new RectF(playerX - 48, 808, playerX + 48, 875);
        canvas.drawBitmap(playerImage, null, shipRect, paint);
        canvas.restore();
    }
    @Override public boolean onTouchEvent(MotionEvent event) {
        if (!running || getWidth() == 0) return false;
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN ||
                event.getActionMasked() == MotionEvent.ACTION_MOVE) {
            playerX = Math.max(48, Math.min(552, event.getX() * 600f / getWidth()));
            invalidate(); return true;
        }
        if (event.getActionMasked() == MotionEvent.ACTION_UP) {
            performClick(); return true;
        }
        return true;
    }
    @Override public boolean performClick() { super.performClick(); return true; }
    @Override protected void onDetachedFromWindow() {
        pause(); super.onDetachedFromWindow();
    }
}
