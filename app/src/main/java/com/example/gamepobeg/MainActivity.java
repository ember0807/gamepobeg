package com.example.gamepobeg;

import android.graphics.Color;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private ImageView imgScene;
    private TextView txtDescription;
    private Button btn1, btn2;

    // Переменная для хранения текущего прогресса
    private int currentLevel = 0;

    // Сценарии: [0]Текст, [1]Картинка, [2]Кнопка1, [3]Кнопка2, [4]Куда ведет Б1, [5]Куда ведет Б2, [6]Тип (0-игра, 1-финал)
    private Object[][] levels = {
            // 0: Старт
            {"Вы стоите в главном зале. Отсюда ведут две дороги.", R.drawable.hall, "Вверх по лестнице", "Вниз в тюрьму", 2, 1, 0},
            // 1: Подземелье
            {"В подземелье темно. Вы видите старый сундук с цепями.", R.drawable.dungeon, "Открыть сундук", "Искать другой выход", 4, 5, 0},
            // 2: Башня
            {"Вы в башне. Высоко над землей. Под окном гора сена.", R.drawable.tower, "Прыгнуть в сено", "Вернуться назад", 6, 0, 0},
            // 3: Финальная дверь (Победа)
            {"Вы открыли дверь найденным ключом! Свобода!", R.drawable.door, "Ура! (Начать заново)", "", 0, 0, 1},
            // 4: Ловушка (Проигрыш)
            {"Сундук оказался ловушкой! Вас схватили стражи.", R.drawable.dungeon, "Попробовать снова", "", 0, 0, 1},
            // 5: Тупик (Проигрыш)
            {"Вы заблудились в бесконечных коридорах и обессилели.", R.drawable.dungeon, "Сдаться", "", 0, 0, 1},
            // 6: Прыжок в сено
            {"Вы удачно приземлились в сено и нашли потайной ход к двери!", R.drawable.door, "Подойти к двери", "Искать другой путь", 3, 5, 0}
    };

    private MediaPlayer backgroundMusic; // Фоновая музыка
    private SoundPool soundPool;
    private int soundDoor, soundFail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Инициализация фоновой музыки (ambient.mp3)
        backgroundMusic = MediaPlayer.create(this, R.raw.ambient);
        if (backgroundMusic != null) {
            backgroundMusic.setLooping(true);
            backgroundMusic.start();
        }

        // 2. Инициализация SoundPool для эффектов
        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        soundPool = new SoundPool.Builder()
                .setMaxStreams(5)
                .setAudioAttributes(attrs)
                .build();

        // Загрузка эффектов
        soundDoor = soundPool.load(this, R.raw.door_open, 1);
        soundFail = soundPool.load(this, R.raw.game_over, 1);

        // Привязка UI
        imgScene = findViewById(R.id.img_scene);
        txtDescription = findViewById(R.id.txt_description);
        btn1 = findViewById(R.id.btn_option1);
        btn2 = findViewById(R.id.btn_option2);

        updateUI();

        // Слушатели нажатий
        btn1.setOnClickListener(v -> {
            currentLevel = (int) levels[currentLevel][4];
            updateUI();
        });

        btn2.setOnClickListener(v -> {
            currentLevel = (int) levels[currentLevel][5];
            updateUI();
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (backgroundMusic != null) backgroundMusic.pause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (backgroundMusic != null) backgroundMusic.start();
    }

    private void updateUI() {
        Object[] current = levels[currentLevel];
        String text = (String) current[0];
        int type = (int) current[6];

        // Обновляем визуальные элементы
        txtDescription.setText(text);
        imgScene.setImageResource((int) current[1]);
        btn1.setText((String) current[2]);

        // Управление звуковыми эффектами
        if (type == 1) { // Финал
            if (text.contains("Свобода")) {
                soundPool.play(soundDoor, 1.0f, 1.0f, 0, 0, 1.0f);
            } else {
                soundPool.play(soundFail, 1.0f, 1.0f, 0, 0, 1.0f);
            }
        } else if (currentLevel != 0) {
            // Звук клика/двери при обычном переходе
            soundPool.play(soundDoor, 0.5f, 0.5f, 0, 0, 1.0f);
        }

        // Логика видимости кнопок
        if (type == 1) {
            btn2.setVisibility(View.GONE);
        } else {
            btn2.setVisibility(View.VISIBLE);
            btn2.setText((String) current[3]);
        }

        // Логика цвета текста
        if (type == 1 && text.contains("Свобода")) {
            txtDescription.setTextColor(Color.GREEN); // Победа
        } else if (type == 1) {
            txtDescription.setTextColor(Color.RED);   // Проигрыш
        } else {
            txtDescription.setTextColor(Color.WHITE); // Игра идет
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (backgroundMusic != null) {
            backgroundMusic.release();
            backgroundMusic = null;
        }
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
    }
}
