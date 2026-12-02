package com.example.spaceshooter;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ResultActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_result);
        UiUtil.applyInsets(findViewById(R.id.root));
        boolean won = getIntent().getBooleanExtra("won", false);
        int score = getIntent().getIntExtra("score", 0);
        String reason = getIntent().getStringExtra("reason");
        ((TextView)findViewById(R.id.tvResult)).setText(won ? "CHIẾN THẮNG!" : "THỬ LẠI NHÉ!");
        ((TextView)findViewById(R.id.tvScore)).setText("Điểm: " + score + "/100");
        ((TextView)findViewById(R.id.tvReason)).setText(reason == null ? "" : reason);
        findViewById(R.id.btnReplay).setOnClickListener(v -> {
            startActivity(new Intent(this, GameActivity.class)); finish();
        });
        findViewById(R.id.btnHome).setOnClickListener(v -> {
            Intent home = new Intent(this, MainActivity.class);
            home.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(home); finish();
        });
    }
}
