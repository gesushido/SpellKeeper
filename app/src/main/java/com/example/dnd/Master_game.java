package com.example.dnd;

import android.os.Bundle;
import android.content.Intent;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;
import java.util.ArrayList;

public class Master_game extends AppCompatActivity {

    private ArrayList<Character> characters;
    private String masterFile;
    private ListView characterList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_master_game);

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

        ImageButton backButton = findViewById(R.id.back_game888);
        characterList = findViewById(R.id.masterCharacterList);

        masterFile = getIntent().getStringExtra("MASTER_FILE");

        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(Master_game.this, MainActivity.class);

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP |
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            startActivity(intent);
            finish();
        });

        if (masterFile == null || masterFile.isEmpty()) {

            Toast.makeText(
                    this,
                    "Файл мастерской не найден",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        // Обработчик нажатия на персонажа
        characterList.setOnItemClickListener(
                (parent, view, position, id) -> {

                    if (characters == null ||
                            position < 0 ||
                            position >= characters.size()) {
                        return;
                    }

                    Character selectedCharacter = characters.get(position);
                    openCharacter(selectedCharacter);
                }
        );
    }

    // Вызывается каждый раз, когда мастерская открывается
    @Override
    protected void onResume() {
        super.onResume();

        if (masterFile != null && characterList != null) {
            loadCharacterList();
        }
    }

    private void loadCharacterList() {

        try {

            // Заново читаем файл мастерской
            characters = MasterGameStorage.loadCharacters(
                    this,
                    masterFile
            );

            ArrayList<String> names = new ArrayList<>();

            for (Character character : characters) {
                names.add(
                        character.getName() +
                                " — уровень " +
                                character.getLevel()
                );
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    R.layout.master_character_item,
                    R.id.text1,
                    names
            );

            characterList.setAdapter(adapter);

        } catch (IOException e) {

            Toast.makeText(
                    this,
                    "Ошибка загрузки персонажей",
                    Toast.LENGTH_LONG
            ).show();

            Log.e(
                    "Master_game",
                    "Ошибка чтения файла мастерской",
                    e
            );
        }
    }

    private void openCharacter(Character character) {

        Intent intent = new Intent(
                Master_game.this,
                Player_game.class
        );

        intent.putExtra("MASTER_FILE", masterFile);

        intent.putExtra(
                "CHARACTER_NAME",
                character.getName()
        );

        intent.putExtra(
                "CHARACTER_CLASS",
                character.getCharacterClass()
        );

        intent.putExtra(
                "CHARACTER_LEVEL",
                character.getLevel()
        );

        intent.putExtra(
                "CHARACTER_FILE",
                character.getFileName()
        );

        startActivity(intent);
    }
}