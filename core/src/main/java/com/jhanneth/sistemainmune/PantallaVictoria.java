package com.jhanneth.sistemainmune;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class PantallaVictoria implements Screen {
    private static final float ANCHO = 1280f, ALTO = 720f;
    private final JuegoBiologia game;
    private final OrthographicCamera camara;
    private final FitViewport viewport;
    private Texture fondo;
    private BitmapFont fuenteTitulo, fuenteSub, fuentePulsar;
    private float tiempo = 0;

    public PantallaVictoria(JuegoBiologia game) {
        this.game = game;
        this.camara = new OrthographicCamera();
        this.viewport = new FitViewport(ANCHO, ALTO, camara);
        create();
    }

    /** Carga todos los recursos de la pantalla. */
    private void create() {
        viewport.apply(true);

        fondo = new Texture(Gdx.files.internal("TANQUE/fondo1.png"));

        fuenteTitulo = new BitmapFont(); fuenteTitulo.getData().setScale(6f);
        fuenteSub = new BitmapFont(); fuenteSub.getData().setScale(3f);
        fuentePulsar = new BitmapFont(); fuentePulsar.getData().setScale(2f);
    }

    @Override
    public void show() {
        game.audio.musica("AUDIO/musica_nivel2");
    }

    @Override
    public void render(float delta) {
        tiempo += delta;

        if (tiempo > 2f && (Gdx.input.justTouched()
            || Gdx.input.isKeyJustPressed(Input.Keys.BACK)
            || Gdx.input.isKeyJustPressed(Input.Keys.ENTER))) {
            game.setScreen(new PantallaInicio(game));
            dispose();
            return;
        }

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        viewport.apply();
        game.batch.setProjectionMatrix(camara.combined);
        game.batch.begin();

        game.batch.setColor(0.3f, 0.7f, 0.3f, 1f); // Tono verdoso de victoria
        game.batch.draw(fondo, 0, 0, ANCHO, ALTO);
        game.batch.setColor(1, 1, 1, 1);

        fuenteTitulo.setColor(1, 0.9f, 0.2f, 1);
        fuenteTitulo.draw(game.batch, "¡MISIÓN CUMPLIDA!", 0, ALTO - 200, ANCHO, Align.center, false);

        fuenteSub.setColor(1, 1, 1, 1);
        fuenteSub.draw(game.batch, "¡Felicitaciones, salvaste al cuerpo humano!", 0, ALTO - 350, ANCHO, Align.center, false);

        fuenteSub.setColor(1f, 0.95f, 0.5f, 1f);
        fuenteSub.draw(game.batch, "Puntaje final: " + game.puntaje, 0, ALTO - 430, ANCHO, Align.center, false);
        fuentePulsar.setColor(1f, 1f, 1f, 1f);
        fuentePulsar.draw(game.batch, "Récord: " + game.record, 0, ALTO - 490, ANCHO, Align.center, false);

        if (tiempo > 2f) {
            float alpha = 0.5f + 0.5f * MathUtils.sin(tiempo * 5f);
            fuentePulsar.setColor(1f, 1f, 1f, alpha);
            fuentePulsar.draw(game.batch, "Toca para volver al inicio", 0, 150, ANCHO, Align.center, false);
        }

        game.batch.end();
    }

    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        fondo.dispose(); fuenteTitulo.dispose(); fuenteSub.dispose(); fuentePulsar.dispose();
    }
}
