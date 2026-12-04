package com.jhanneth.sistemainmune;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class JuegoBiologia extends Game {
    public SpriteBatch batch;
    public GestorAudio audio;

    // Recursos compartidos por todas las pantallas (botones, paneles, etc.)
    public Texture blanco;
    public Texture circulo;
    public TextureRegion mitadIzq, mitadDer; // extremos redondeados de los botones
    public BitmapFont fuenteUI;

    // Puntaje de la partida y mejor puntaje guardado en el celular
    public int puntaje = 0;
    public int record = 0;
    private Preferences prefs;

    // Se activa cuando el jugador pulsa SALIR (o "Atrás" en el inicio)
    private boolean cerrando = false;

    @Override
    public void create() {
        batch = new SpriteBatch();
        audio = new GestorAudio();

        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        blanco = new Texture(pm);
        pm.dispose();

        Pixmap pc = new Pixmap(128, 128, Pixmap.Format.RGBA8888);
        pc.setColor(Color.WHITE);
        pc.fillCircle(64, 64, 63);
        circulo = new Texture(pc);
        circulo.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pc.dispose();
        mitadIzq = new TextureRegion(circulo, 0, 0, 64, 128);
        mitadDer = new TextureRegion(circulo, 64, 0, 64, 128);

        fuenteUI = new BitmapFont();
        fuenteUI.getData().setScale(2f);
        // Letras más suaves (sin el aspecto pixelado al agrandarlas)
        fuenteUI.setUseIntegerPositions(false);
        fuenteUI.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        // Récord guardado de partidas anteriores
        prefs = Gdx.app.getPreferences("sistema_inmune");
        record = prefs.getInteger("record", 0);

        // Permite capturar el botón "Atrás" del celular dentro del juego
        Gdx.input.setCatchKey(Input.Keys.BACK, true);

        setScreen(new PantallaInicio(this));
    }

    /** Suma (o resta, con número negativo) puntos. El puntaje nunca baja de 0. */
    public void sumarPuntos(int cantidad) {
        puntaje = Math.max(0, puntaje + cantidad);
    }

    /** Guarda el puntaje actual si supera al récord. */
    public void registrarRecord() {
        if (puntaje > record) {
            record = puntaje;
            prefs.putInteger("record", record);
            prefs.flush();
        }
    }

    /**
     * Cierra el juego por completo: detiene la música, libera todo y
     * termina el proceso para que no siga consumiendo recursos.
     */
    public void salir() {
        if (cerrando) return;
        cerrando = true;
        audio.detenerMusica();
        Gdx.app.exit(); // libGDX llamará a dispose() enseguida
    }

    /**
     * Busca una imagen en assets/ y, si no está ahí, en assets/TANQUE/.
     * Así funciona sin importar en qué carpeta subiste escudo.png o inyeccion1.png.
     */
    public static FileHandle ruta(String nombre) {
        String[] opciones = {nombre, "TANQUE/" + nombre};
        for (String o : opciones) {
            FileHandle f = Gdx.files.internal(o);
            if (f.exists()) return f;
        }
        return Gdx.files.internal(nombre);
    }

    @Override
    public void render() {
        if (cerrando) return; // ya no se dibuja nada mientras se cierra
        super.render();
    }

    @Override
    public void dispose() {
        registrarRecord();

        Screen actual = getScreen();
        if (actual != null) actual.dispose();
        audio.dispose();
        fuenteUI.dispose();
        circulo.dispose();
        blanco.dispose();
        batch.dispose();

        // Si el cierre fue pedido con el botón SALIR, se termina el proceso por completo
        if (cerrando) {
            System.exit(0);
        }
    }
}
