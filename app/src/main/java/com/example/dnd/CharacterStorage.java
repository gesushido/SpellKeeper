package com.example.dnd;

import android.content.Context;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class CharacterStorage {

    // Папка с сохранениями
    private static File getCharacterDirectory(Context context) {
        File directory = new File(context.getFilesDir(), "characters");

        if (!directory.exists()) {
            directory.mkdirs();
        }

        return directory;
    }

    // Чтение всех данных персонажа из файла
    private static LinkedHashMap<String, String> readCharacterData(File file)
            throws IOException {

        LinkedHashMap<String, String> data = new LinkedHashMap<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        new FileInputStream(file),
                        StandardCharsets.UTF_8))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] parts = line.split("=", 2);

                if (parts.length == 2) {
                    data.put(parts[0], parts[1]);
                }
            }
        }

        return data;
    }

    // Запись всех данных персонажа в файл
    private static void writeCharacterData(
            File file,
            LinkedHashMap<String, String> data) throws IOException {

        try (OutputStreamWriter writer = new OutputStreamWriter(
                new FileOutputStream(file),
                StandardCharsets.UTF_8)) {

            for (Map.Entry<String, String> entry : data.entrySet()) {

                writer.write(entry.getKey() + "=" + entry.getValue() + "\n");
            }
        }
    }

    // Сохранение нового персонажа
    public static File saveCharacter(Context context, Character character)
            throws IOException {

        File directory = getCharacterDirectory(context);

        String fileName = "character_" + UUID.randomUUID() + ".txt";

        File file = new File(directory, fileName);

        LinkedHashMap<String, String> data = new LinkedHashMap<>();

        data.put("name", character.getName());
        data.put("characterClass", character.getCharacterClass());
        data.put("level", String.valueOf(character.getLevel()));

        writeCharacterData(file, data);

        return file;
    }

    // Загрузка всех персонажей
    public static ArrayList<Character> loadCharacters(Context context)
            throws IOException {

        ArrayList<Character> characters = new ArrayList<>();

        File directory = getCharacterDirectory(context);

        File[] files = directory.listFiles();

        if (files == null) {
            return characters;
        }

        for (File file : files) {

            if (!file.isFile() || !file.getName().endsWith(".txt")) {
                continue;
            }

            LinkedHashMap<String, String> data = readCharacterData(file);

            String name = data.getOrDefault("name", "");
            String characterClass = data.getOrDefault("characterClass", "");
            int level = 1;

            try {
                level = Integer.parseInt(data.getOrDefault("level", "1"));
            } catch (NumberFormatException ignored) {
            }

            if (!name.isEmpty() && !characterClass.isEmpty()) {

                Character character = new Character(
                        name,
                        characterClass,
                        level
                );

                character.setFileName(file.getName());

                characters.add(character);
            }
        }

        return characters;
    }

    // Обновление уровня персонажа
    public static void updateCharacterLevel(
            Context context,
            String fileName,
            int newLevel) throws IOException {

        File file = new File(
                getCharacterDirectory(context),
                fileName
        );

        if (!file.exists()) {
            throw new IOException("Файл персонажа не найден");
        }

        LinkedHashMap<String, String> data = readCharacterData(file);

        data.put("level", String.valueOf(newLevel));

        writeCharacterData(file, data);
    }

    // Сохранение ячеек заклинаний
    public static void saveSpellSlots(
            Context context,
            String fileName,
            int[] slots) throws IOException {

        if (slots == null || slots.length != 9) {
            throw new IOException("Неверный массив ячеек заклинаний");
        }

        File file = new File(
                getCharacterDirectory(context),
                fileName
        );

        if (!file.exists()) {
            throw new IOException("Файл персонажа не найден");
        }

        LinkedHashMap<String, String> data = readCharacterData(file);

        StringBuilder slotsData = new StringBuilder();

        for (int i = 0; i < slots.length; i++) {

            if (i > 0) {
                slotsData.append(",");
            }

            slotsData.append(slots[i]);
        }

        data.put("spellSlots", slotsData.toString());

        writeCharacterData(file, data);
    }

    // Загрузка ячеек заклинаний
    public static int[] loadSpellSlots(
            Context context,
            String fileName) throws IOException {

        File file = new File(
                getCharacterDirectory(context),
                fileName
        );

        if (!file.exists()) {
            throw new IOException("Файл персонажа не найден");
        }

        LinkedHashMap<String, String> data = readCharacterData(file);

        String slotsData = data.get("spellSlots");

        // Если сохранённых ячеек ещё нет
        if (slotsData == null || slotsData.isEmpty()) {
            return null;
        }

        String[] parts = slotsData.split(",");

        if (parts.length != 9) {
            throw new IOException("Некорректные данные ячеек");
        }

        int[] slots = new int[9];

        try {

            for (int i = 0; i < slots.length; i++) {
                slots[i] = Integer.parseInt(parts[i]);
            }

        } catch (NumberFormatException e) {

            throw new IOException("Ошибка чтения ячеек заклинаний", e);
        }

        return slots;
    }

    // Удаление всех сохранений
    public static void deleteAllCharacters(Context context)
            throws IOException {

        File directory = getCharacterDirectory(context);

        if (!directory.exists()) {
            return;
        }

        File[] files = directory.listFiles();

        if (files == null) {
            throw new IOException("Не удалось получить список сохранений");
        }

        for (File file : files) {

            if (file.isFile() && file.getName().endsWith(".txt")) {

                if (!file.delete()) {
                    throw new IOException(
                            "Не удалось удалить файл: " + file.getName()
                    );
                }
            }
        }
    }
}