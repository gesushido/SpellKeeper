
package com.example.dnd;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import android.widget.EditText;
import android.util.Log;
import android.content.Intent;
import android.net.Uri;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.File;
import java.io.IOException;

public class CreateCharacter extends AppCompatActivity {

    private boolean masterMode;
    private String masterFile;
    private int masterTotal;
    private int masterCurrent;

    private EditText nameInput;
    private EditText levelInput;
    private Spinner classSpinner;
    private ImageButton createButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_create_character);

        masterMode = getIntent().getBooleanExtra("MASTER_MODE", false);
        masterFile = getIntent().getStringExtra("MASTER_FILE");
        masterTotal = getIntent().getIntExtra("MASTER_TOTAL", 0);
        masterCurrent = getIntent().getIntExtra("MASTER_CURRENT", 1);

        ImageButton backButton = findViewById(R.id.back_game_2);
        nameInput = findViewById(R.id.name_ch);
        levelInput = findViewById(R.id.editText2);
        classSpinner = findViewById(R.id.characterClass);
        createButton = findViewById(R.id.createCharacter);

        backButton.setOnClickListener(v -> finish());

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

        String[] classes = {
                "Класс персонажа",
                "Бард",
                "Жрец",
                "Друид",
                "Паладин",
                "Следопыт",
                "Чародей",
                "Колдун",
                "Волшебник"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_item,
                classes
        ) {
            @Override
            public boolean isEnabled(int position) {
                return position != 0;
            }
        };

        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);

        classSpinner.setAdapter(adapter);

        classSpinner.setPopupBackgroundResource(
                R.drawable.spinner_popup_background
        );

        createButton.setOnClickListener(v -> {

            String name = nameInput.getText().toString().trim();
            String levelText = levelInput.getText().toString().trim();

            if (name.isEmpty()) {
                nameInput.setError("Введите имя персонажа");
                return;
            }

            if (name.length() > 16) {
                nameInput.setError("Имя не должно превышать 16 символов");
                return;
            }

            if (classSpinner.getSelectedItemPosition() == 0) {
                Toast.makeText(
                        this,
                        "Выберите класс персонажа",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            if (levelText.isEmpty()) {
                levelInput.setError("Введите уровень");
                return;
            }

            int level;

            try {
                level = Integer.parseInt(levelText);
            } catch (NumberFormatException e) {
                levelInput.setError("Введите корректный уровень");
                return;
            }

            if (level < 1 || level > 20) {
                levelInput.setError("Уровень должен быть от 1 до 20");
                return;
            }

            // Проверяем имя на наличие предупреждений
            if (showNameWarning(name)) {
                return;
            }

            // Если предупреждение не требуется, продолжаем создание
            createCharacter(name, level);
        });
    }


    // Проверка имени и показ системного предупреждения

    private boolean showNameWarning(String name) {

        String warning = null;
        if (name.equalsIgnoreCase("Геральт")) {
            warning = "Вы уверены, что хотите назвать персонажа именем Белого Волка?";
        } else if (name.equalsIgnoreCase("Йеннифэр")) {
            warning = "Надеемся, вы готовы к непростым отношениям.";
        } else if (name.equalsIgnoreCase("Трисс")) {
            warning = "А вы уверены, что не перепутали её с Йеннифэр?";
        } else if (name.equalsIgnoreCase("Весемир")) {
            warning = "Старый Волк одобряет ваш выбор.";
        } else if (name.equalsIgnoreCase("Ламберт")) {
            warning = "Медальон не дрожит. Но характер у вас подозрительный.";
        } else if (name.equalsIgnoreCase("Эскель")) {
            warning = "Хороший выбор. Главное — не связываться с проклятиями.";
        } else if (name.equalsIgnoreCase("Лютик")) {
            warning = "Надеемся, у вашего персонажа хотя бы есть талант к музыке.";
        } else if (name.equalsIgnoreCase("Золтан")) {
            warning = "За такой выбор полагается кружка доброго эля.";
        } else if (name.equalsIgnoreCase("Эмгыр")) {
            warning = "Вы уверены, что хотите столько проблем с наследниками?";
        } else if (name.equalsIgnoreCase("Радовид")) {
            warning = "Ведьмаку придётся брать за этот заказ двойную плату.";
        } else if (name.equalsIgnoreCase("Зельда")) {
            warning = "Так ведь его зовут Линк...";
        } else if (name.equalsIgnoreCase("Александр") ||
                name.equalsIgnoreCase("Саня")) {
            warning = "Саня лох?";
        } else if (name.equalsIgnoreCase("Павел") ||
                name.equalsIgnoreCase("Паша")) {
            warning = "Да, да, это я.";
        } else if (name.equalsIgnoreCase("Ярик") ||
                name.equalsIgnoreCase("Ярослав")) {
            warning = "Только не пускайте его в школу, пожалуйста.";
        } else if (name.equalsIgnoreCase("Илья")) {
            warning = "А кто это?";
        } else if (name.equalsIgnoreCase("Ваня") ||
                name.equalsIgnoreCase("Иван")) {
            warning = "Во всё виноват староста...";
        } if (name.equalsIgnoreCase("Арагорн")) {
            warning = "Вы уверены, что готовы принять корону Гондора?";
        } else if (name.equalsIgnoreCase("Гэндальф")) {
            warning = "Волшебник никогда не опаздывает. А вы?";
        } else if (name.equalsIgnoreCase("Фродо")) {
            warning = "Надеемся, вы не собираетесь отправляться в Мордор.";
        } else if (name.equalsIgnoreCase("Голлум")) {
            warning = "Моя прелесть... Вы уверены в своём выборе?";
        } else if (name.equalsIgnoreCase("Саурон")) {
            warning = "Одного Кольца вам будет недостаточно.";
        } else if (name.equalsIgnoreCase("Леголас")) {
            warning = "Лук уже при вас. Осталось научиться попадать.";
        } else if (name.equalsIgnoreCase("Гимли")) {
            warning = "Надеемся, вы не собираетесь считать каждое убийство орка.";
        } else if (name.equalsIgnoreCase("Боромир")) {
            warning = "Кольцо — плохая идея. Просто поверьте.";
        } if (name.equalsIgnoreCase("Тирион")) {
            warning = "Большие амбиции для человека небольшого роста.";
        } else if (name.equalsIgnoreCase("Дейнерис")) {
            warning = "Драконы в комплект не входят.";
        } else if (name.equalsIgnoreCase("Джон Сноу")) {
            warning = "Ты ничего не знаете, Джон Сноу.";
        } else if (name.equalsIgnoreCase("Нед")) {
            warning = "Зима близко. И, возможно, неприятности.";
        } else if (name.equalsIgnoreCase("Серсея")) {
            warning = "Надеемся, вы не планируете взрывать столицу.";
        } else if (name.equalsIgnoreCase("Джейме")) {
            warning = "Меч красивый. Но репутация сомнительная.";
        } else if (name.equalsIgnoreCase("Петир")) {
            warning = "Хаос — это лестница. Только не забудьте, куда она ведёт.";
        } else if (name.equalsIgnoreCase("Сандор")) {
            warning = "Надеемся, вы не боитесь огня.";
        } if (name.equalsIgnoreCase("Мерлин")) {
            warning = "Вы уверены, что готовы к ответственности за магические эксперименты?";
        } else if (name.equalsIgnoreCase("Артур")) {
            warning = "Надеемся, вы уже нашли Экскалибур.";
        } else if (name.equalsIgnoreCase("Ланселот")) {
            warning = "С рыцарской честью у вас всё в порядке?";
        } else if (name.equalsIgnoreCase("Дракула")) {
            warning = "Вампиризм не входит в стандартный набор способностей.";
        } else if (name.equalsIgnoreCase("Конан")) {
            warning = "Меч есть. А думать кто будет?";
        } else if (name.equalsIgnoreCase("Эльминстер")) {
            warning = "Вам точно хватит ячеек заклинаний?";
        } else if (name.equalsIgnoreCase("Дриззт")) {
            warning = "Два клинка — это хорошо. Но где ваша пантера?";
        } else if (name.equalsIgnoreCase("Минск")) {
            warning = "Бу одобряет!";
        } else if (name.equalsIgnoreCase("Раистлин")) {
            warning = "Надеемся, вы не собираетесь становиться богом.";
        } else if (name.equalsIgnoreCase("Геральт из Ривии")) {
            warning = "Вам не кажется, что одного ведьмака в этой компании достаточно?";
        }

        if (warning == null) {
            return false;
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Вы уверены?")
                .setMessage(warning)
                .setPositiveButton("Да", (d, which) -> {

                    int level = Integer.parseInt(
                            levelInput.getText().toString().trim()
                    );

                    createCharacter(name, level);
                })
                .setNegativeButton("Нет", null)
                .create();

        dialog.setOnShowListener(d -> {

            // Чёрный фон с прозрачностью
            dialog.getWindow().setBackgroundDrawable(
                    new android.graphics.drawable.ColorDrawable(
                            android.graphics.Color.argb(220, 0, 0, 0)
                    )
            );

            // Белый заголовок и сообщение
            int white = android.graphics.Color.WHITE;

            android.widget.TextView title =
                    dialog.findViewById(androidx.appcompat.R.id.alertTitle);

            if (title != null) {
                title.setTextColor(white);
            }

            android.widget.TextView message =
                    dialog.findViewById(android.R.id.message);

            if (message != null) {
                message.setTextColor(white);
            }

            // Белые кнопки
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setTextColor(white);

            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                    .setTextColor(white);
        });

        dialog.show();

        return true;
    }



    // Создание и сохранение персонажа
    private void createCharacter(String name, int level) {

        String characterClass =
                classSpinner.getSelectedItem().toString();

        Character character = new Character(
                name,
                characterClass,
                level
        );

        createButton.setEnabled(false);

        try {

            File savedFile = CharacterStorage.saveCharacter(
                    this,
                    character
            );

            Intent nextIntent;

            if (masterMode) {

                // Добавляем персонажа в общий файл мастерской
                MasterGameStorage.addCharacter(
                        this,
                        masterFile,
                        character,
                        savedFile.getName()
                );

                if (masterCurrent < masterTotal) {

                    // Создаём следующего персонажа
                    nextIntent = new Intent(
                            CreateCharacter.this,
                            CreateCharacter.class
                    );

                    nextIntent.putExtra("MASTER_MODE", true);
                    nextIntent.putExtra("MASTER_FILE", masterFile);
                    nextIntent.putExtra("MASTER_TOTAL", masterTotal);
                    nextIntent.putExtra(
                            "MASTER_CURRENT",
                            masterCurrent + 1
                    );

                } else {

                    // Все персонажи созданы — открываем мастерскую
                    Toast.makeText(
                            this,
                            "Все персонажи созданы!",
                            Toast.LENGTH_SHORT
                    ).show();

                    nextIntent = new Intent(
                            CreateCharacter.this,
                            Master_game.class
                    );

                    nextIntent.putExtra("MASTER_FILE", masterFile);
                }

            } else {

                // Обычный режим создания персонажа
                Toast.makeText(
                        this,
                        "Персонаж успешно создан!",
                        Toast.LENGTH_SHORT
                ).show();

                nextIntent = new Intent(
                        CreateCharacter.this,
                        Player_game.class
                );

                nextIntent.putExtra("CHARACTER_NAME", name);
                nextIntent.putExtra("CHARACTER_CLASS", characterClass);
                nextIntent.putExtra("CHARACTER_LEVEL", level);
                nextIntent.putExtra("CHARACTER_FILE", savedFile.getName());
            }

            // Проверяем, нужно ли запускать пасхальное видео

// Определяем, какое видео нужно запустить
            int videoResource = 0;

            if (isCatName(name)) {
                videoResource = R.raw.cat;

            } else if (isRevanName(name)) {
                videoResource = R.raw.revan;

            } else if (isJohnName(name)) {
                videoResource = R.raw.john;

            } else if (isTargaryenName(name)) {
                videoResource = R.raw.targaryen;

            } else if (isImperatorName(name)) {
                videoResource = R.raw.imperator;
            }

            if (videoResource != 0) {

                Uri videoUri = Uri.parse(
                        "android.resource://" +
                                getPackageName() +
                                "/" +
                                videoResource
                );

                Intent videoIntent = VideoActivity.createIntent(
                        this,
                        videoUri,
                        nextIntent
                );

                startActivity(videoIntent);

            } else {

                // Если специального видео нет — обычный переход
                startActivity(nextIntent);
            }

            finish();

            finish();

        } catch (IOException e) {

            createButton.setEnabled(true);

            Toast.makeText(
                    this,
                    "Ошибка при сохранении персонажа",
                    Toast.LENGTH_LONG
            ).show();

            Log.e(
                    "CreateCharacter",
                    "Ошибка при сохранении персонажа",
                    e
            );
        }
    }


    // Проверка секретного имени
    private boolean isCatName(String name) {

        if (name == null) {
            return false;
        }

        return name.equalsIgnoreCase("кот")
                || name.equalsIgnoreCase("cat");
    }
    private boolean isRevanName(String name) {

        if (name == null) {
            return false;
        }

        return name.equalsIgnoreCase("Реван")
                || name.equalsIgnoreCase("Revan");
    }
    private boolean isJohnName(String name) {

        if (name == null) {
            return false;
        }

        return name.equalsIgnoreCase("Джон Сноу")
                || name.equalsIgnoreCase("John Show");
    }
    private boolean isTargaryenName(String name) {

        if (name == null) {
            return false;
        }

        return name.equalsIgnoreCase("Targaryen")
                || name.equalsIgnoreCase("Таргариен");
    }
    private boolean isImperatorName(String name) {

        if (name == null) {
            return false;
        }

        return name.equalsIgnoreCase("Император")
                || name.equalsIgnoreCase("Imperator");
    }



}
