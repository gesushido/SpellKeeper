package com.example.dnd;

import android.os.Bundle;
import android.content.Intent;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;


public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        overridePendingTransition(0, 0);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ImageButton exitGame = findViewById(R.id.exit_game);
        exitGame.setOnClickListener(v -> {
            finish();
        });
        ImageButton startGame = findViewById(R.id.start_game);
        ImageButton load_game = findViewById(R.id.load_game);
        startGame.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, Choicegame.class);
            startActivity(intent);
        });
        load_game.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, Load_game.class);
            startActivity(intent);
        });
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

    }
}