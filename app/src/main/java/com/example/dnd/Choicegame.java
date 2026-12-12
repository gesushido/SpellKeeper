package com.example.dnd;

import android.os.Bundle;
import android.content.Intent;

import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class Choicegame extends AppCompatActivity {
    boolean isMaster = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_choicegame);
        ImageButton backButton = findViewById(R.id.back_game);
        backButton.setOnClickListener(v -> {
            finish();
        });
        ImageButton masterButton = findViewById(R.id.master_game);
        ImageButton playerButton = findViewById(R.id.player_game);

        ///masterButton.setOnClickListener(v -> {
            ///Intent intent = new Intent(Choicegame.this, Main_game.class);
            ///intent.putExtra("IS_MASTER", true);
            ///startActivity(intent);
        ///});
        masterButton.setOnClickListener(v -> {
            Intent intent = new Intent(Choicegame.this, Create_master.class);
            startActivity(intent);
        });
        playerButton.setOnClickListener(v -> {
            Intent intent = new Intent(Choicegame.this, CreateCharacter.class);
            startActivity(intent);
        });
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}