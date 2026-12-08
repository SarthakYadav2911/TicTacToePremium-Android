
package com.sarthak.tictactoepremium;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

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

        btnOffline.setOnClickListener(v ->
                Toast.makeText(this,
                        "Offline mode selected!",
                        Toast.LENGTH_SHORT).show()
        );

        btnAI.setOnClickListener(v ->
                Toast.makeText(this,
                        "AI mode selected!",
                        Toast.LENGTH_SHORT).show()
        );

        btnOnline.setOnClickListener(v ->
                Toast.makeText(this,
                        "Online multiplayer coming soon!",
                        Toast.LENGTH_SHORT).show()
        );
    }
}
