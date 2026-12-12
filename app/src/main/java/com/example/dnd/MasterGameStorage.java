
package com.example.dnd;

import android.content.Context;
import android.util.Base64;
import android.util.Log;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.UUID;

public class MasterGameStorage {

    private static final String TAG = "MasterGameStorage";

    // Получение папки мастерских
    private static File getMasterDirectory(Context context) {

        File directory = new File(context.getFilesDir(), "masters");

        if (!directory.exists() && !directory.mkdirs()) {
            throw new IllegalStateException(
                    "Не удалось создать папку мастерских"
            );
        }

        return directory;
    }

    // Получение файла мастерской
    private static File getMasterFile(
            Context context,
            String fileName
    ) throws IOException {

        if (fileName == null
                || !fileName.startsWith("master_")
                || !fileName.endsWith(".txt")
                || fileName.contains("/")
                || fileName.contains("\\")) {

            throw new IOException("Некорректное имя файла мастерской");
        }

        File file = new File(getMasterDirectory(context), fileName);

        if (!file.exists() || !file.isFile()) {
            throw new IOException("Файл мастерской не найден");
        }

        return file;
    }

    // Создание нового файла мастерской
    public static String createMasterGame(Context context)
            throws IOException {

        File directory = getMasterDirectory(context);

        String fileName = "master_" + UUID.randomUUID() + ".txt";

        File file = new File(directory, fileName);

        if (!file.createNewFile()) {
            throw new IOException("Не удалось создать файл мастерской");
        }

        return fileName;
    }

    // Кодирование текста
    private static String encode(String value) {

        return Base64.encodeToString(
                value.getBytes(StandardCharsets.UTF_8),
                Base64.NO_WRAP
        );
    }

    // Декодирование текста
    private static String decode(String value) {

        return new String(
                Base64.decode(value, Base64.DEFAULT),
                StandardCharsets.UTF_8
        );
    }

    // Добавление персонажа в файл мастерской
    public static void addCharacter(
            Context context,
            String masterFileName,
            Character character,
            String characterFile
    ) throws IOException {

        if (character == null
                || characterFile == null
                || characterFile.isEmpty()) {

            throw new IOException("Некорректные данные персонажа");
        }

        File file = getMasterFile(context, masterFileName);

        String line =
                encode(character.getName()) + "\t"
                        + encode(character.getCharacterClass()) + "\t"
                        + character.getLevel() + "\t"
                        + encode(characterFile);

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(
                        new FileOutputStream(file, true),
                        StandardCharsets.UTF_8
                ))) {

            writer.write(line);
            writer.newLine();
        }

        Log.d(TAG, "Персонаж добавлен: " + character.getName());
    }

    // Загрузка персонажей из файла мастерской
    public static ArrayList<Character> loadCharacters(
            Context context,
            String masterFileName
    ) throws IOException {

        ArrayList<Character> characters = new ArrayList<>();

        File file = getMasterFile(context, masterFileName);

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        new FileInputStream(file),
                        StandardCharsets.UTF_8
                ))) {

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\t", -1);

                if (parts.length != 4) {
                    throw new IOException(
                            "Некорректная запись персонажа в мастерской"
                    );
                }

                try {

                    String name = decode(parts[0]);
                    String characterClass = decode(parts[1]);
                    int level = Integer.parseInt(parts[2]);
                    String characterFile = decode(parts[3]);

                    if (level < 1 || level > 20) {
                        throw new IOException(
                                "Некорректный уровень персонажа: " + name
                        );
                    }

                    Character character = new Character(
                            name,
                            characterClass,
                            level
                    );

                    character.setFileName(characterFile);

                    characters.add(character);

                } catch (IllegalArgumentException e) {

                    throw new IOException(
                            "Ошибка чтения данных персонажа",
                            e
                    );
                }
            }
        }

        Log.d(TAG, "Загружено персонажей: " + characters.size());

        return characters;
    }

    // Обновление уровня персонажа
    public static void updateCharacterLevel(
            Context context,
            String masterFileName,
            String characterFile,
            int newLevel
    ) throws IOException {

        if (characterFile == null || characterFile.isEmpty()) {
            throw new IOException("Имя файла персонажа не указано");
        }

        if (newLevel < 1 || newLevel > 20) {
            throw new IOException("Некорректный уровень персонажа");
        }

        File file = getMasterFile(context, masterFileName);

        ArrayList<String> lines = new ArrayList<>();

        boolean characterFound = false;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        new FileInputStream(file),
                        StandardCharsets.UTF_8
                ))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] parts = line.split("\t", -1);

                if (parts.length == 4) {

                    String savedCharacterFile;

                    try {
                        savedCharacterFile = decode(parts[3]);
                    } catch (IllegalArgumentException e) {
                        throw new IOException(
                                "Ошибка декодирования файла персонажа",
                                e
                        );
                    }

                    if (savedCharacterFile.equals(characterFile)) {

                        if (characterFound) {
                            throw new IOException(
                                    "В мастерской обнаружена повторная запись персонажа"
                            );
                        }

                        parts[2] = String.valueOf(newLevel);

                        line = parts[0] + "\t"
                                + parts[1] + "\t"
                                + parts[2] + "\t"
                                + parts[3];

                        characterFound = true;
                    }
                }

                lines.add(line);
            }
        }

        // Если персонаж не найден, не перезаписываем файл
        if (!characterFound) {

            Log.e(
                    TAG,
                    "Персонаж не найден. Файл: " + characterFile
            );

            throw new IOException(
                    "Персонаж не найден в файле мастерской"
            );
        }

        // Перезаписываем файл с новым уровнем
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(
                        new FileOutputStream(file, false),
                        StandardCharsets.UTF_8
                ))) {

            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }

        Log.d(
                TAG,
                "Уровень персонажа обновлён: "
                        + characterFile
                        + ", новый уровень: "
                        + newLevel
        );
    }

    // Получение списка всех файлов мастерских
    public static ArrayList<String> getMasterFiles(Context context)
            throws IOException {

        File directory = getMasterDirectory(context);

        File[] files = directory.listFiles();

        if (files == null) {
            throw new IOException(
                    "Не удалось прочитать папку мастерских"
            );
        }

        ArrayList<String> masterFiles = new ArrayList<>();

        for (File file : files) {

            if (file.isFile()
                    && file.getName().startsWith("master_")
                    && file.getName().endsWith(".txt")) {

                masterFiles.add(file.getName());
            }
        }

        Log.d(
                TAG,
                "Найдено файлов мастерских: " + masterFiles.size()
        );

        return masterFiles;
    }

    // Удаление всех файлов мастерских
    public static void deleteAllMasterGames(Context context)
            throws IOException {

        File directory = getMasterDirectory(context);

        File[] files = directory.listFiles();

        if (files == null) {
            throw new IOException(
                    "Не удалось прочитать папку мастерских"
            );
        }

        for (File file : files) {

            if (file.isFile()
                    && file.getName().startsWith("master_")
                    && file.getName().endsWith(".txt")) {

                if (!file.delete()) {
                    throw new IOException(
                            "Не удалось удалить мастерскую: "
                                    + file.getName()
                    );
                }

                Log.d(
                        TAG,
                        "Мастерская удалена: " + file.getName()
                );
            }
        }
    }
}
