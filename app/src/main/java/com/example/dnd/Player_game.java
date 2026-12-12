
package com.example.dnd;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.ImageButton;
import android.widget.Toast;
import android.util.Log;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;

public class Player_game extends AppCompatActivity {

    private int level;

    private String characterFile;
    private String characterClass;
    private String masterFile;

    // Кнопки уменьшения ячеек
    private TextView[] minusButtons = new TextView[9];

    // Текущее количество ячеек
    private int[] currentSpellSlots = new int[9];

    // Текстовые поля ячеек заклинаний
    private TextView[] spellSlots = new TextView[9];


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_player_game);

        // Получение элементов интерфейса
        TextView nameText = findViewById(R.id.nameText);
        TextView classText = findViewById(R.id.classText);
        TextView levelText = findViewById(R.id.levelText);

        ImageButton backButton = findViewById(R.id.back_game_6);
        ImageButton levelUpButton = findViewById(R.id.level_up);

        ImageButton rest1Button = findViewById(R.id.rest_1);
        ImageButton rest2Button = findViewById(R.id.rest_2);

        masterFile = getIntent().getStringExtra("MASTER_FILE");

        // Получаем данные персонажа
        String name = getIntent().getStringExtra("CHARACTER_NAME");
        characterClass = getIntent().getStringExtra("CHARACTER_CLASS");

        level = getIntent().getIntExtra("CHARACTER_LEVEL", 1);
        characterFile = getIntent().getStringExtra("CHARACTER_FILE");


        // Отображаем данные персонажа
        nameText.setText(name);
        classText.setText(characterClass);
        levelText.setText(String.valueOf(level));


        // Получение текстовых полей ячеек
        spellSlots[0] = findViewById(R.id.text_cast_zh1);
        spellSlots[1] = findViewById(R.id.text_cast_zh2);
        spellSlots[2] = findViewById(R.id.text_cast_zh3);
        spellSlots[3] = findViewById(R.id.text_cast_zh4);
        spellSlots[4] = findViewById(R.id.text_cast_zh5);
        spellSlots[5] = findViewById(R.id.text_cast_zh6);
        spellSlots[6] = findViewById(R.id.text_cast_zh7);
        spellSlots[7] = findViewById(R.id.text_cast_zh8);
        spellSlots[8] = findViewById(R.id.text_cast_zh9);


        // Получение кнопок уменьшения ячеек
        minusButtons[0] = findViewById(R.id.minus_game1);
        minusButtons[1] = findViewById(R.id.minus_game2);
        minusButtons[2] = findViewById(R.id.minus_game3);
        minusButtons[3] = findViewById(R.id.minus_game4);
        minusButtons[4] = findViewById(R.id.minus_game5);
        minusButtons[5] = findViewById(R.id.minus_game6);
        minusButtons[6] = findViewById(R.id.minus_game7);
        minusButtons[7] = findViewById(R.id.minus_game8);
        minusButtons[8] = findViewById(R.id.minus_game9);


        // Загружаем сохранённые ячейки заклинаний
        try {

            int[] savedSlots = CharacterStorage.loadSpellSlots(
                    this,
                    characterFile
            );

            if (savedSlots != null) {

                setSpellSlots(savedSlots);

            } else {

                // Если сохранённых ячеек ещё нет,
                // рассчитываем их по классу и уровню
                updateSpellSlots();
            }

        } catch (IOException e) {

            Log.e("Player_game", "Ошибка загрузки ячеек", e);

            Toast.makeText(
                    this,
                    "Не удалось загрузить ячейки!",
                    Toast.LENGTH_SHORT
            ).show();

            updateSpellSlots();
        }


        // Уменьшение количества ячеек
        for (int i = 0; i < minusButtons.length; i++) {

            final int index = i;

            minusButtons[i].setOnClickListener(v -> {

                if (currentSpellSlots[index] > 0) {

                    currentSpellSlots[index]--;

                    spellSlots[index].setText(
                            String.valueOf(currentSpellSlots[index])
                    );

                    // Сохраняем ячейки после расходования
                    try {

                        saveCurrentSpellSlots();

                    } catch (IOException e) {

                        Log.e(
                                "Player_game",
                                "Ошибка сохранения ячеек",
                                e
                        );

                        Toast.makeText(
                                this,
                                "Не удалось сохранить ячейки!",
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                } else {

                    Toast.makeText(
                            this,
                            "Ячейки этого уровня закончились!",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        }


        // Короткий отдых
        rest1Button.setOnClickListener(v -> {

            if (isWarlock()) {

                // Колдун восстанавливает ячейки
                updateSpellSlots();

                try {

                    saveCurrentSpellSlots();

                    Toast.makeText(
                            this,
                            "Ячейки восстановлены!",
                            Toast.LENGTH_SHORT
                    ).show();

                } catch (IOException e) {

                    Log.e(
                            "Player_game",
                            "Ошибка сохранения после короткого отдыха",
                            e
                    );

                    Toast.makeText(
                            this,
                            "Ошибка сохранения!",
                            Toast.LENGTH_SHORT
                    ).show();
                }

            } else {

                Toast.makeText(
                        this,
                        "Короткий отдых не восстанавливает ячейки этого класса!",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });


        // Продолжительный отдых
        rest2Button.setOnClickListener(v -> {

            // Восстанавливаем ячейки всем классам
            updateSpellSlots();

            try {

                saveCurrentSpellSlots();

                Toast.makeText(
                        this,
                        "Ячейки восстановлены!",
                        Toast.LENGTH_SHORT
                ).show();

            } catch (IOException e) {

                Log.e(
                        "Player_game",
                        "Ошибка сохранения после продолжительного отдыха",
                        e
                );

                Toast.makeText(
                        this,
                        "Ошибка сохранения!",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });


        // Кнопка возврата
        backButton.setOnClickListener(v -> {
            saveAndExit();
        });


        // Обработка системной кнопки назад
        getOnBackPressedDispatcher().addCallback(
                this,
                new OnBackPressedCallback(true) {

                    @Override
                    public void handleOnBackPressed() {
                        saveAndExit();
                    }
                }
        );


        // Системные отступы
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


        // Повышение уровня персонажа
        levelUpButton.setOnClickListener(v -> {

            if (level < 20) {

                int newLevel = level + 1;

                try {

                    // Сохраняем новый уровень в индивидуальный файл
                    CharacterStorage.updateCharacterLevel(
                            this,
                            characterFile,
                            newLevel
                    );

                    // Если персонаж открыт через мастерскую,
                    // обновляем также общий файл мастерской
                    if (masterFile != null && !masterFile.isEmpty()) {

                        MasterGameStorage.updateCharacterLevel(
                                this,
                                masterFile,
                                characterFile,
                                newLevel
                        );
                    }

                    Log.d("Player_game", "Файл персонажа: " + characterFile);
                    Log.d("Player_game", "Файл мастерской: " + masterFile);
                    Log.d("Player_game", "Новый уровень: " + newLevel);

                    // Обновляем переменную уровня
                    level = newLevel;

                    // Обновляем отображение
                    levelText.setText(String.valueOf(level));

                    // Пересчитываем ячейки заклинаний
                    updateSpellSlots();

                    // Сохраняем новые ячейки
                    saveCurrentSpellSlots();

                    Toast.makeText(
                            this,
                            "Уровень сохранён!",
                            Toast.LENGTH_SHORT
                    ).show();

                } catch (IOException e) {

                    Toast.makeText(
                            this,
                            "Ошибка сохранения уровня",
                            Toast.LENGTH_LONG
                    ).show();

                    Log.e(
                            "Player_game",
                            "Ошибка обновления уровня",
                            e
                    );
                }

            } else {

                Toast.makeText(
                        this,
                        "Достигнут максимальный уровень!",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }


    // Определяем, куда возвращаться после игры
    private void navigateBack() {

        if (masterFile != null && !masterFile.isEmpty()) {

            // Персонаж открыт через мастерскую.
            // Закрываем Player_game и возвращаемся
            // к уже существующей Master_game.
            finish();

        } else {

            // Обычная игра
            Intent intent = new Intent(
                    Player_game.this,
                    MainActivity.class
            );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP |
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            startActivity(intent);

            finish();
        }
    }


    // Проверка, является ли персонаж Колдуном
    private boolean isWarlock() {

        return characterClass != null &&
                (
                        characterClass.equalsIgnoreCase("Колдун") ||
                                characterClass.equalsIgnoreCase("Warlock")
                );
    }


    // Обновление отображения ячеек заклинаний
    private void updateSpellSlots() {

        int[] slots = calculateSpellSlots(characterClass, level);

        for (int i = 0; i < spellSlots.length; i++) {

            // Записываем новое количество ячеек
            currentSpellSlots[i] = slots[i];

            // Обновляем отображение
            spellSlots[i].setText(
                    String.valueOf(currentSpellSlots[i])
            );
        }
    }


    // Загружает сохранённые значения ячеек в интерфейс
    private void setSpellSlots(int[] slots) {

        for (int i = 0; i < spellSlots.length; i++) {

            currentSpellSlots[i] = slots[i];

            spellSlots[i].setText(
                    String.valueOf(currentSpellSlots[i])
            );
        }
    }


    // Сохраняет текущие значения ячеек
    private void saveCurrentSpellSlots() throws IOException {

        CharacterStorage.saveSpellSlots(
                this,
                characterFile,
                currentSpellSlots
        );
    }


    // Сохраняет ячейки перед выходом
    private void saveAndExit() {

        try {

            saveCurrentSpellSlots();

        } catch (IOException e) {

            Log.e(
                    "Player_game",
                    "Ошибка сохранения перед выходом",
                    e
            );

            Toast.makeText(
                    this,
                    "Не удалось сохранить ячейки!",
                    Toast.LENGTH_SHORT
            ).show();
        }

        // После сохранения возвращаемся на нужный экран
        navigateBack();
    }


    // Расчёт количества ячеек заклинаний
    private int[] calculateSpellSlots(String characterClass, int level) {

        int[] slots = new int[9];

        if (characterClass == null) {
            return slots;
        }


        // Полные заклинатели
        if (characterClass.equalsIgnoreCase("Волшебник") ||
                characterClass.equalsIgnoreCase("Жрец") ||
                characterClass.equalsIgnoreCase("Друид") ||
                characterClass.equalsIgnoreCase("Бард") ||
                characterClass.equalsIgnoreCase("Чародей") ||
                characterClass.equalsIgnoreCase("Wizard") ||
                characterClass.equalsIgnoreCase("Cleric") ||
                characterClass.equalsIgnoreCase("Druid") ||
                characterClass.equalsIgnoreCase("Bard") ||
                characterClass.equalsIgnoreCase("Sorcerer")) {

            setFullCasterSlots(slots, level);

        }

        // Половинные заклинатели
        else if (characterClass.equalsIgnoreCase("Паладин") ||
                characterClass.equalsIgnoreCase("Следопыт") ||
                characterClass.equalsIgnoreCase("Paladin") ||
                characterClass.equalsIgnoreCase("Ranger")) {

            setHalfCasterSlots(slots, level);

        }

        // Колдун
        else if (characterClass.equalsIgnoreCase("Колдун") ||
                characterClass.equalsIgnoreCase("Warlock")) {

            setWarlockSlots(slots, level);
        }

        return slots;
    }


    // Полные заклинатели: бард, жрец, друид, волшебник, чародей
    private void setFullCasterSlots(int[] slots, int level) {

        if (level >= 1) slots[0] = 2;
        if (level >= 2) slots[0] = 3;

        if (level >= 3) {
            slots[0] = 4;
            slots[1] = 2;
        }

        if (level >= 4) slots[1] = 3;

        if (level >= 5) slots[2] = 2;
        if (level >= 6) slots[2] = 3;

        if (level >= 7) slots[3] = 1;
        if (level >= 8) slots[3] = 2;

        if (level >= 9) {
            slots[3] = 3;
            slots[4] = 1;
        }

        if (level >= 10) slots[4] = 2;

        if (level >= 11) slots[5] = 1;
        if (level >= 13) slots[6] = 1;
        if (level >= 15) slots[7] = 1;
        if (level >= 17) slots[8] = 1;

        if (level >= 18) slots[4] = 3;
        if (level >= 19) slots[5] = 2;
        if (level >= 20) slots[6] = 2;
    }


    // Половинные заклинатели: паладин, следопыт
    private void setHalfCasterSlots(int[] slots, int level) {

        if (level >= 2) slots[0] = 2;
        if (level >= 3) slots[0] = 3;

        if (level >= 5) {
            slots[0] = 4;
            slots[1] = 2;
        }

        if (level >= 7) slots[1] = 3;

        if (level >= 9) slots[2] = 2;
        if (level >= 11) slots[2] = 3;

        if (level >= 13) slots[3] = 1;
        if (level >= 15) slots[3] = 2;
        if (level >= 17) slots[3] = 3;
        if (level >= 17) slots[4] = 1;

        if (level >= 19) slots[4] = 2;
    }


    // Колдун
    private void setWarlockSlots(int[] slots, int level) {

        if (level >= 17) {
            slots[4] = 4;
        } else if (level >= 11) {
            slots[4] = 3;
        } else if (level >= 9) {
            slots[4] = 2;
        } else if (level >= 7) {
            slots[3] = 2;
        } else if (level >= 5) {
            slots[2] = 2;
        } else if (level >= 3) {
            slots[1] = 2;
        } else if (level >= 2) {
            slots[0] = 2;
        } else if (level >= 1) {
            slots[0] = 1;
        }
    }

}
