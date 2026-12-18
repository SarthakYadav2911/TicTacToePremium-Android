
package com.sarthak.tictactoepremium.screens;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.sarthak.tictactoepremium.R;

public class AISetupActivity extends AppCompatActivity {

    private Button btnEasy, btnMedium, btnHard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_setup);

        btnEasy = findViewById(R.id.btnEasy);
        btnMedium = findViewById(R.id.btnMedium);
        btnHard = findViewById(R.id.btnHard);

        btnEasy.setOnClickListener(v -> startAIGame("EASY"));

        btnMedium.setOnClickListener(v -> startAIGame("MEDIUM"));

        btnHard.setOnClickListener(v -> startAIGame("HARD"));
    }

    private void startAIGame(String difficulty) {

        Intent intent = new Intent(AISetupActivity.this, GameActivity.class);

        intent.putExtra("GAME_MODE", "AI");
        intent.putExtra("AI_DIFFICULTY", difficulty);

        startActivity(intent);
    }
}
