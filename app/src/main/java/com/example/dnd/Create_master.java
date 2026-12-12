
package com.example.dnd;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.EditText;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;

public class Create_master extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_create_master);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {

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
                }
        );

        ImageButton exitGame = findViewById(R.id.back_game999);
        ImageButton continueButton = findViewById(R.id.cont);

        EditText countInput = findViewById(R.id.editTextText);

        exitGame.setOnClickListener(v -> finish());

        continueButton.setOnClickListener(v -> {

            String countText = countInput.getText().toString().trim();

            if (countText.isEmpty()) {
                countInput.setError("Введите количество персонажей");
                return;
            }

            int count;

            try {
                count = Integer.parseInt(countText);
            } catch (NumberFormatException e) {
                countInput.setError("Введите корректное число");
                return;
            }

            if (count < 1 || count > 100) {
                countInput.setError(
                        "Количество персонажей должно быть от 1 до 100"
                );
                return;
            }

            try {

                String masterFile = MasterGameStorage.createMasterGame(this);

                Intent intent = new Intent(
                        Create_master.this,
                        CreateCharacter.class
                );

                intent.putExtra("MASTER_MODE", true);
                intent.putExtra("MASTER_FILE", masterFile);
                intent.putExtra("MASTER_TOTAL", count);
                intent.putExtra("MASTER_CURRENT", 1);

                startActivity(intent);

            } catch (IOException e) {

                Toast.makeText(
                        this,
                        "Ошибка создания мастерской",
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }
}
