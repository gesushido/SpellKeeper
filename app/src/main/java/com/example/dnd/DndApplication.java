
package com.example.dnd;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.util.Log;
import android.view.WindowManager;

import androidx.annotation.NonNull;

public class DndApplication extends Application {

    private int activityCount = 0;

    @Override
    public void onCreate() {
        super.onCreate();

        Log.d("MusicManager", "DndApplication запущен");

        registerActivityLifecycleCallbacks(
                new ActivityLifecycleCallbacks() {

                    @Override
                    public void onActivityCreated(
                            @NonNull Activity activity,
                            Bundle savedInstanceState) {

                        // Скрываем верхнюю строку состояния телефона
                        activity.getWindow().setFlags(
                                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                                WindowManager.LayoutParams.FLAG_FULLSCREEN
                        );
                    }

                    @Override
                    public void onActivityStarted(@NonNull Activity activity) {
                        activityCount++;

                        Log.d("MusicManager",
                                "Открыт экран: " + activity.getClass().getSimpleName());

                        if (activityCount == 1) {
                            Log.d("MusicManager", "Вызов start()");
                            MusicManager.start(getApplicationContext());
                        }
                    }

                    @Override
                    public void onActivityStopped(@NonNull Activity activity) {
                        activityCount--;

                        Log.d("MusicManager",
                                "Экран остановлен. Активных экранов: " + activityCount);

                        if (activityCount == 0) {
                            Log.d("MusicManager", "Вызов pause()");
                            MusicManager.pause();
                        }
                    }

                    @Override
                    public void onActivityResumed(@NonNull Activity activity) {}

                    @Override
                    public void onActivityPaused(@NonNull Activity activity) {}

                    @Override
                    public void onActivitySaveInstanceState(
                            @NonNull Activity activity,
                            @NonNull Bundle outState) {}

                    @Override
                    public void onActivityDestroyed(@NonNull Activity activity) {}
                }
        );
    }
}
