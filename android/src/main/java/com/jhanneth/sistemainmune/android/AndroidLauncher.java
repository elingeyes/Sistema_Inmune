package com.jhanneth.sistemainmune.android;

import android.os.Bundle;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import com.jhanneth.sistemainmune.JuegoBiologia;

/** Launches the Android application. */
public class AndroidLauncher extends AndroidApplication {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AndroidApplicationConfiguration configuration = new AndroidApplicationConfiguration();

        configuration.useImmersiveMode = true;
        // El tanque se mueve inclinando el celular, por eso el acelerómetro queda activo
        configuration.useAccelerometer = true;
        configuration.useCompass = false;

        initialize(new JuegoAndroid(), configuration);
    }

    /**
     * Juego para Android: aquí quedan a la vista los tres métodos principales
     * del ciclo de vida (create, render y dispose). Cada uno hace su trabajo
     * llamando a la clase JuegoBiologia del módulo core.
     */
    public static class JuegoAndroid extends JuegoBiologia {

        /** Se ejecuta una sola vez al iniciar el juego. */
        @Override
        public void create() {
            Gdx.app.log("SistemaInmune", "create(): se inicia el juego");
            super.create();
        }

        /** Se ejecuta en cada cuadro (unas 60 veces por segundo). */
        @Override
        public void render() {
            super.render();
        }

        /** Se ejecuta al cerrar el juego: libera texturas, fuentes y audio. */
        @Override
        public void dispose() {
            Gdx.app.log("SistemaInmune", "dispose(): se liberan los recursos");
            super.dispose();
        }
    }
}
