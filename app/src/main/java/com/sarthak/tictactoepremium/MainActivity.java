
package com.sarthak.tictactoepremium;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.sarthak.tictactoepremium.screens.ProfileActivity;
import com.sarthak.tictactoepremium.screens.GameActivity;
import com.sarthak.tictactoepremium.screens.AISetupActivity;
import com.sarthak.tictactoepremium.screens.OnlineSetupActivity;
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());

        setContentView(R.layout.activity_main);

        View mainView = findViewById(R.id.main);

        ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {

            Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
            );

            v.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    systemBars.bottom
            );

            return insets;
        });

        Button btnOffline = findViewById(R.id.btnOffline);
        Button btnAI = findViewById(R.id.btnAI);
        Button btnOnline = findViewById(R.id.btnOnline);

        View tvProfile = findViewById(R.id.tvProfile);

        tvProfile.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
            startActivity(intent);
        });
        // Open offline TicTacToe game
        btnOffline.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, GameActivity.class);
            startActivity(intent);
        });

        // Open AI difficulty selection screen
        btnAI.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AISetupActivity.class);
            startActivity(intent);
        });


        // Open Online Multiplayer setup screen
        btnOnline.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, OnlineSetupActivity.class);
            startActivity(intent);
        });
    }
}
