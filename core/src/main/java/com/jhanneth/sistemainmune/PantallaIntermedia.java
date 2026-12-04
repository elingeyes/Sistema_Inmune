package com.jhanneth.sistemainmune;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class PantallaIntermedia implements Screen {
    private static final float ANCHO = 1280f, ALTO = 720f;
    private final JuegoBiologia game;
    private final int nivel;
    private final OrthographicCamera camara;
    private final FitViewport viewport;
    private final Vector3 toque = new Vector3();

    private Texture fondo;
    private Texture texVirus, texBacteria, texHongo;
    private BitmapFont fuenteTitulo, fuenteNombres, fuenteArma, fuenteParpadeo;
    private Boton btnMenu;
    private float tiempo = 0;

    private String nombreVirus, nombreBacteria, nombreHongo;

    public PantallaIntermedia(JuegoBiologia game, int nivel) {
        this.game = game;
        this.nivel = nivel;
        this.camara = new OrthographicCamera();
        this.viewport = new FitViewport(ANCHO, ALTO, camara);
        create();
    }

    /** Carga todos los recursos de la pantalla. */
    private void create() {
        viewport.apply(true);

        fondo = new Texture(Gdx.files.internal("TANQUE/intermedio" + nivel + ".jpg"));
        texVirus = new Texture(Gdx.files.internal("TANQUE/virus" + nivel + ".png"));
        texBacteria = new Texture(Gdx.files.internal("TANQUE/bacteria" + nivel + ".png"));
        texHongo = new Texture(Gdx.files.internal("TANQUE/hongo" + nivel + ".png"));

        fuenteTitulo = new BitmapFont(); fuenteTitulo.getData().setScale(3.5f);
        fuenteNombres = new BitmapFont(); fuenteNombres.getData().setScale(2f);
        fuenteArma = new BitmapFont(); fuenteArma.getData().setScale(1.8f);
        fuenteParpadeo = new BitmapFont(); fuenteParpadeo.getData().setScale(2.5f);

        btnMenu = new Boton("MENÚ", 20f, 20f, 170f, 56f, new Color(0.2f, 0.4f, 0.8f, 1f));

        if (nivel == 1) {
            nombreVirus = "Bacteriófago"; nombreBacteria = "Escherichia"; nombreHongo = "Amanita";
        } else if (nivel == 2) {
            nombreVirus = "Coronavirus"; nombreBacteria = "Bacteria con esporas"; nombreHongo = "Morchella";
        } else {
            nombreVirus = "Virus de Influenza"; nombreBacteria = "Bacteria con flagelos"; nombreHongo = "Cantharellus";
        }
    }

    @Override
    public void show() {
        game.audio.musica("AUDIO/musica_inicio");
    }

    private void irAlMenu() {
        game.setScreen(new PantallaInicio(game));
        dispose();
    }

    @Override
    public void render(float delta) {
        tiempo += delta;

        if (Gdx.input.isKeyJustPressed(Input.Keys.BACK) || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            irAlMenu();
            return;
        }

        if (tiempo > 0.5f && Gdx.input.justTouched()) {
            toque.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            viewport.unproject(toque);
            if (btnMenu.contiene(toque.x, toque.y)) {
                irAlMenu();
            } else {
                game.setScreen(new PantallaJuego(game, nivel));
                dispose();
            }
            return;
        }

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        viewport.apply();
        game.batch.setProjectionMatrix(camara.combined);
        game.batch.begin();

        game.batch.setColor(0.4f, 0.4f, 0.4f, 1f);
        game.batch.draw(fondo, 0, 0, ANCHO, ALTO);
        game.batch.setColor(1, 1, 1, 1);

        fuenteTitulo.setColor(1, 1, 1, 1);
        fuenteTitulo.draw(game.batch, "INFORMACIÓN SOBRE MICROORGANISMOS", 0, ALTO - 60, ANCHO, Align.center, false);
        fuenteTitulo.draw(game.batch, "- NIVEL " + nivel + " -", 0, ALTO - 120, ANCHO, Align.center, false);

        // VIRUS (Izquierda)
        game.batch.draw(texVirus, 180, 350, 160, 160);
        fuenteNombres.setColor(0.3f, 1f, 0.3f, 1);
        fuenteNombres.draw(game.batch, nombreVirus, 80, 320, 360, Align.center, true);
        fuenteArma.setColor(1, 1, 1, 1);
        fuenteArma.draw(game.batch, "Atacar con:\nANTIVIRAL", 80, 250, 360, Align.center, true);

        // BACTERIA (Centro)
        game.batch.draw(texBacteria, 560, 350, 160, 160);
        fuenteNombres.setColor(0.3f, 1f, 0.3f, 1);
        fuenteNombres.draw(game.batch, nombreBacteria, 460, 320, 360, Align.center, true);
        fuenteArma.setColor(1, 1, 1, 1);
        fuenteArma.draw(game.batch, "Atacar con:\nANTIBIÓTICO", 460, 250, 360, Align.center, true);

        // HONGO (Derecha)
        game.batch.draw(texHongo, 940, 350, 160, 160);
        fuenteNombres.setColor(0.3f, 1f, 0.3f, 1);
        fuenteNombres.draw(game.batch, nombreHongo, 840, 320, 360, Align.center, true);
        fuenteArma.setColor(1, 1, 1, 1);
        fuenteArma.draw(game.batch, "Atacar con:\nANTIMICÓTICO", 840, 250, 360, Align.center, true);

        // Consejo sobre el poder de la inyección
        fuenteArma.setColor(0.6f, 1f, 0.7f, 1);
        fuenteArma.draw(game.batch, "Consejo: atrapa la INYECCIÓN para reducir la infección a 1/3",
            0, 165, ANCHO, Align.center, false);

        float alpha = 0.65f + 0.35f * MathUtils.sin(tiempo * 4f);
        fuenteParpadeo.setColor(1f, 1f, 0.4f, alpha);
        fuenteParpadeo.draw(game.batch, "Toca la pantalla para iniciar la misión", 0, 100, ANCHO, Align.center, false);

        // Puntaje acumulado
        fuenteArma.setColor(1f, 0.95f, 0.5f, 1f);
        fuenteArma.draw(game.batch, "Puntaje: " + game.puntaje + "   Récord: " + game.record,
            0, 50, ANCHO - 20, Align.right, false);

        btnMenu.dibujar(game);

        game.batch.setColor(1, 1, 1, 1);
        game.batch.end();
    }

    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        fondo.dispose(); texVirus.dispose(); texBacteria.dispose(); texHongo.dispose();
        fuenteTitulo.dispose(); fuenteNombres.dispose(); fuenteArma.dispose(); fuenteParpadeo.dispose();
    }
}
