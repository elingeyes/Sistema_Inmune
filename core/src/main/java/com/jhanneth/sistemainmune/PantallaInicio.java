package com.jhanneth.sistemainmune;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class PantallaInicio implements Screen {
    private static final float ANCHO = 1280f, ALTO = 720f;

    // Panel "Grado / Materia" (arriba, en el centro)
    private static final float PANEL_W = 380f, PANEL_H = 120f;

    private final JuegoBiologia game;
    private final OrthographicCamera camara = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(ANCHO, ALTO, camara);
    private final Vector3 toque = new Vector3();

    private Texture fondo, escudo;
    private BitmapFont fuenteTitulo, fuenteChica, fuentePanel;
    private Boton btnJugar, btnSalir;
    private Boton pulsado = null; // botón que tiene el dedo encima
    private float tiempo = 0;

    public PantallaInicio(JuegoBiologia game) {
        this.game = game;
        create();
    }

    /** Crea una fuente con filtro suave para que no se vea pixelada al agrandarla. */
    private BitmapFont crearFuente(float escala) {
        BitmapFont f = new BitmapFont();
        f.getData().setScale(escala);
        f.setUseIntegerPositions(false);
        f.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return f;
    }

    /** Carga todos los recursos de la pantalla. */
    private void create() {
        viewport.apply(true);

        fondo = new Texture(Gdx.files.internal("TANQUE/fondo1.png"));
        fondo.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        // El escudo es opcional: si no se encuentra, el juego sigue funcionando sin él
        FileHandle fEscudo = JuegoBiologia.ruta("escudo.png");
        if (fEscudo.exists()) {
            escudo = new Texture(fEscudo);
            escudo.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        }

        fuenteTitulo = crearFuente(4.5f);
        fuenteChica = crearFuente(1.8f);
        fuentePanel = crearFuente(2f);

        // Colores de los botones (R, G, B de 0 a 1): primero el fondo, luego la letra.
        // JUGAR: rosa bebé (late suavemente). SALIR: verde agua.
        btnJugar = new Boton("JUGAR", ANCHO / 2f - 170f, 200f, 340f, 80f,
            new Color(1.00f, 0.72f, 0.83f, 1f), new Color(0.55f, 0.08f, 0.35f, 1f)).pulsando();
        btnSalir = new Boton("SALIR", ANCHO / 2f - 120f, 100f, 240f, 70f,
            new Color(0.40f, 0.87f, 0.80f, 1f), new Color(0.00f, 0.32f, 0.33f, 1f));
    }

    @Override
    public void show() {
        game.audio.musica("AUDIO/musica_inicio");
    }

    private void jugar() {
        game.puntaje = 0; // nueva partida: el puntaje empieza en cero
        game.setScreen(new PantallaIntermedia(game, 1));
        dispose();
    }

    private void texto(BitmapFont f, String s, float x, float y, float w, int align, float r, float g, float b) {
        f.setColor(0f, 0f, 0f, 0.8f);
        f.draw(game.batch, s, x + 2, y - 2, w, align, false);
        f.setColor(r, g, b, 1f);
        f.draw(game.batch, s, x, y, w, align, false);
    }

    /** Título con contorno oscuro y relleno dorado. */
    private void titulo(String s, float y) {
        float c = 4f;
        float[][] desplazamientos = {
            {-c, 0}, {c, 0}, {0, -c}, {0, c}, {-c, -c}, {c, -c}, {-c, c}, {c, c}};
        fuenteTitulo.setColor(0.05f, 0.15f, 0.20f, 1f);
        for (float[] o : desplazamientos) {
            fuenteTitulo.draw(game.batch, s, o[0], y + o[1], ANCHO, Align.center, false);
        }
        fuenteTitulo.setColor(1f, 0.95f, 0.50f, 1f);
        fuenteTitulo.draw(game.batch, s, 0, y, ANCHO, Align.center, false);
    }

    @Override
    public void render(float delta) {
        tiempo += delta;

        // Botón "Atrás" del celular (o ESC en PC) cierra el juego desde el menú
        if (Gdx.input.isKeyJustPressed(Input.Keys.BACK) || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.salir();
            return;
        }
        if (tiempo > 0.4f && Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            jugar();
            return;
        }

        // Los botones se activan al soltar el dedo sobre ellos
        if (tiempo > 0.4f) {
            if (Gdx.input.isTouched()) {
                toque.set(Gdx.input.getX(), Gdx.input.getY(), 0);
                viewport.unproject(toque);
                pulsado = null;
                if (btnSalir.contiene(toque.x, toque.y)) pulsado = btnSalir;
                else if (btnJugar.contiene(toque.x, toque.y)) pulsado = btnJugar;
                btnJugar.setPresionado(pulsado == btnJugar);
                btnSalir.setPresionado(pulsado == btnSalir);
            } else {
                btnJugar.setPresionado(false);
                btnSalir.setPresionado(false);
                if (pulsado != null) {
                    Boton b = pulsado;
                    pulsado = null;
                    if (b == btnSalir) {
                        game.salir(); // cierra el juego por completo
                        return;
                    }
                    jugar();
                    return;
                }
            }
        }

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        game.batch.setProjectionMatrix(camara.combined);
        game.batch.begin();

        // Fondo oscurecido
        game.batch.setColor(0.45f, 0.45f, 0.45f, 1f);
        game.batch.draw(fondo, 0, 0, ANCHO, ALTO);
        game.batch.setColor(1, 1, 1, 1);

        // Escudo grande en la esquina superior derecha (mantiene su proporción)
        if (escudo != null) {
            float maxW = 300f, maxH = 270f;
            float esc = Math.min(maxW / escudo.getWidth(), maxH / escudo.getHeight());
            float w = escudo.getWidth() * esc;
            float h = escudo.getHeight() * esc;
            game.batch.draw(escudo, ANCHO - w - 30f, ALTO - h - 20f, w, h);
        }

        // Panel con Grado / Materia arriba en el centro
        float px = (ANCHO - PANEL_W) / 2f;
        float py = ALTO - 20f - PANEL_H;
        game.batch.setColor(1f, 1f, 1f, 0.85f);
        game.batch.draw(game.blanco, px - 3, py - 3, PANEL_W + 6, PANEL_H + 6);
        game.batch.setColor(0f, 0f, 0f, 0.65f);
        game.batch.draw(game.blanco, px, py, PANEL_W, PANEL_H);
        game.batch.setColor(1, 1, 1, 1);
        fuentePanel.setColor(1f, 1f, 1f, 1f);
        fuentePanel.draw(game.batch, "Grado: 4to Sec\nMateria: Biologia", px, py + PANEL_H - 28f, PANEL_W, Align.center, false);

        // Título
        titulo("SISTEMA INMUNE", ALTO - 185f);

        // Instrucciones
        texto(fuenteChica, "Elige el medicamento correcto para cada microbio", 0, 420f, ANCHO, Align.center, 1f, 1f, 1f);
        texto(fuenteChica, "Inclina el celular para mover el tanque", 0, 380f, ANCHO, Align.center, 1f, 1f, 1f);
        texto(fuenteChica, "Atrapa la inyección para reducir la infección", 0, 340f, ANCHO, Align.center, 0.5f, 1f, 0.6f);

        // Récord y crédito
        texto(fuenteChica, "Récord: " + game.record, 30f, 60f, 400f, Align.left, 1f, 0.95f, 0.5f);
        texto(fuenteChica, "Realizado por: Jhanneth Cruz", 0, 60f, ANCHO - 20f, Align.right, 1f, 1f, 1f);

        // Botones
        btnJugar.dibujar(game);
        btnSalir.dibujar(game);

        game.batch.setColor(1, 1, 1, 1);
        game.batch.end();
    }

    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        fondo.dispose();
        if (escudo != null) escudo.dispose();
        fuenteTitulo.dispose();
        fuenteChica.dispose();
        fuentePanel.dispose();
    }
}
