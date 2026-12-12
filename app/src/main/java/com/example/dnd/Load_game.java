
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
import java.util.HashSet;

public class Load_game extends AppCompatActivity {

    private ListView saveList;

    private ArrayList<String> masterFiles;
    private ArrayList<Character> normalCharacters;

    // Типы сохранений
    private static final int TYPE_MASTER = 0;
    private static final int TYPE_CHARACTER = 1;

    private ArrayList<Integer> saveTypes;
    private ArrayList<Integer> savePositions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_load_game);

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

        ImageButton backButton = findViewById(R.id.backgame1);
        ImageButton deleteButton = findViewById(R.id.clean_game);

        saveList = findViewById(R.id.saveList);

        backButton.setOnClickListener(v -> finish());

        deleteButton.setOnClickListener(v -> deleteAllSaves());

        saveList.setOnItemClickListener((parent, view, position, id) -> {

            if (position < 0 || position >= saveTypes.size()) {
                return;
            }

            int type = saveTypes.get(position);
            int index = savePositions.get(position);

            if (type == TYPE_MASTER) {
                openMasterGame(index);
            } else {
                openNormalCharacter(index);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        loadSaveList();
    }

    // Загрузка списка сохранений
    private void loadSaveList() {

        masterFiles = new ArrayList<>();
        normalCharacters = new ArrayList<>();

        saveTypes = new ArrayList<>();
        savePositions = new ArrayList<>();

        ArrayList<String> names = new ArrayList<>();

        // Файлы персонажей, уже включённых в мастерские
        HashSet<String> masterCharacterFiles = new HashSet<>();

        try {

            // 1. Загружаем мастерские
            masterFiles = MasterGameStorage.getMasterFiles(this);

            for (int i = 0; i < masterFiles.size(); i++) {

                String masterFile = masterFiles.get(i);

                ArrayList<Character> characters =
                        MasterGameStorage.loadCharacters(this, masterFile);

                if (!characters.isEmpty()) {

                    names.add("Мастерская " + (i + 1));

                    saveTypes.add(TYPE_MASTER);
                    savePositions.add(i);

                    // Запоминаем файлы персонажей этой мастерской
                    for (Character character : characters) {

                        String characterFile = character.getFileName();

                        if (characterFile != null && !characterFile.isEmpty()) {
                            masterCharacterFiles.add(characterFile);
                        }
                    }
                }
            }

            // 2. Загружаем обычных персонажей
            normalCharacters = CharacterStorage.loadCharacters(this);

            for (int i = 0; i < normalCharacters.size(); i++) {

                Character character = normalCharacters.get(i);

                // Не показываем персонажей, уже входящих в мастерские
                if (masterCharacterFiles.contains(character.getFileName())) {
                    continue;
                }

                names.add(character.getName());

                saveTypes.add(TYPE_CHARACTER);
                savePositions.add(i);
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    R.layout.character_list_item,
                    R.id.characterName,
                    names
            );

            saveList.setAdapter(adapter);

            if (names.isEmpty()) {

                Toast.makeText(
                        this,
                        "Сохранений пока нет",
                        Toast.LENGTH_SHORT
                ).show();
            }

        } catch (IOException e) {

            Toast.makeText(
                    this,
                    "Ошибка загрузки сохранений",
                    Toast.LENGTH_LONG
            ).show();

            Log.e(
                    "Load_game",
                    "Ошибка чтения сохранений",
                    e
            );
        }
    }

    // Открытие мастерской
    private void openMasterGame(int position) {

        String masterFile = masterFiles.get(position);

        Intent intent = new Intent(
                Load_game.this,
                Master_game.class
        );

        intent.putExtra("MASTER_FILE", masterFile);

        startActivity(intent);
    }

    // Открытие обычного персонажа
    private void openNormalCharacter(int position) {

        Character character = normalCharacters.get(position);

        Intent intent = new Intent(
                Load_game.this,
                Player_game.class
        );

        intent.putExtra("CHARACTER_NAME", character.getName());
        intent.putExtra("CHARACTER_CLASS", character.getCharacterClass());
        intent.putExtra("CHARACTER_LEVEL", character.getLevel());
        intent.putExtra("CHARACTER_FILE", character.getFileName());

        startActivity(intent);
    }

    // Удаление всех сохранений
    private void deleteAllSaves() {

        try {

            MasterGameStorage.deleteAllMasterGames(this);

            CharacterStorage.deleteAllCharacters(this);

            Toast.makeText(
                    this,
                    "Все сохранения удалены",
                    Toast.LENGTH_SHORT
            ).show();

            loadSaveList();

        } catch (IOException e) {

            Toast.makeText(
                    this,
                    "Ошибка удаления сохранений",
                    Toast.LENGTH_LONG
            ).show();

            Log.e(
                    "Load_game",
                    "Ошибка удаления сохранений",
                    e
            );
        }
    }
}
