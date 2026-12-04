package com.jhanneth.sistemainmune;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Align;

/**
 * Botón en forma de pastilla con brillo y "microbios" flotando dentro.
 * Puede latir (pulsando) y encogerse al presionarlo.
 * Se usa en el inicio (JUGAR / SALIR) y en los niveles (MENÚ).
 */
public class Boton {
    public final Rectangle area;
    private final String texto;
    private final Color color;
    private final Color colorTexto;
    private final Color colorRelieve;

    private boolean pulsar = false;
    private boolean presionado = false;
    private float t = 0;

    /** Botón con texto blanco. */
    public Boton(String texto, float x, float y, float ancho, float alto, Color color) {
        this(texto, x, y, ancho, alto, color, Color.WHITE);
    }

    /** Botón con color de texto propio (útil para botones claros). */
    public Boton(String texto, float x, float y, float ancho, float alto, Color color, Color colorTexto) {
        this.area = new Rectangle(x, y, ancho, alto);
        this.texto = texto;
        this.color = color;
        this.colorTexto = new Color(colorTexto);

        // Relieve del texto: claro si la letra es oscura, oscuro si la letra es clara
        float luminosidad = 0.3f * colorTexto.r + 0.59f * colorTexto.g + 0.11f * colorTexto.b;
        this.colorRelieve = luminosidad > 0.6f ? new Color(0f, 0f, 0f, 0.45f) : new Color(1f, 1f, 1f, 0.55f);
    }

    /** Hace que el botón "lata" suavemente para llamar la atención. */
    public Boton pulsando() {
        pulsar = true;
        return this;
    }

    public void setPresionado(boolean presionado) {
        this.presionado = presionado;
    }

    public boolean contiene(float x, float y) {
        return area.contains(x, y);
    }

    /** Dibuja una pastilla (rectángulo con extremos redondeados) sin superposiciones. */
    private void pastilla(JuegoBiologia game, float x, float y, float w, float h) {
        float r = h / 2f;
        game.batch.draw(game.mitadIzq, x, y, r, h);
        game.batch.draw(game.mitadDer, x + w - r, y, r, h);
        game.batch.draw(game.blanco, x + r - 0.5f, y, w - h + 1f, h);
    }

    /** Debe llamarse entre batch.begin() y batch.end(). */
    public void dibujar(JuegoBiologia game) {
        t += Gdx.graphics.getDeltaTime();

        float escala = 1f;
        if (pulsar) escala += 0.035f * MathUtils.sin(t * 3.5f);
        if (presionado) escala = 0.94f;

        float w = area.width * escala;
        float h = area.height * escala;
        float x = area.x + (area.width - w) / 2f;
        float y = area.y + (area.height - h) / 2f;

        // Sombra (más pegada cuando el botón está presionado)
        game.batch.setColor(0f, 0f, 0f, 0.35f);
        pastilla(game, x + 2f, y - (presionado ? 2f : 6f), w, h);

        // Borde blanco
        game.batch.setColor(1f, 1f, 1f, 0.95f);
        pastilla(game, x - 4f, y - 4f, w + 8f, h + 8f);

        // Relleno
        game.batch.setColor(color);
        pastilla(game, x, y, w, h);

        // Brillo en la parte de arriba
        game.batch.setColor(1f, 1f, 1f, 0.35f);
        pastilla(game, x + h * 0.30f, y + h * 0.58f, w - h * 0.60f, h * 0.34f);

        // "Microbios" que flotan dentro del botón
        float flota = MathUtils.sin(t * 2f) * h * 0.04f;
        float b1 = h * 0.26f, b2 = h * 0.16f, b3 = h * 0.20f;
        game.batch.setColor(1f, 1f, 1f, 0.28f);
        game.batch.draw(game.circulo, x + h * 0.38f, y + h * 0.20f + flota, b1, b1);
        game.batch.draw(game.circulo, x + h * 0.72f, y + h * 0.48f - flota, b2, b2);
        game.batch.draw(game.circulo, x + w - h * 0.62f, y + h * 0.22f - flota, b3, b3);
        game.batch.draw(game.circulo, x + w - h * 0.95f, y + h * 0.50f + flota, b2, b2);
        game.batch.setColor(1f, 1f, 1f, 1f);

        // Texto con relieve
        float ty = y + h / 2f + game.fuenteUI.getCapHeight() / 2f;
        game.fuenteUI.setColor(colorRelieve);
        game.fuenteUI.draw(game.batch, texto, x + 1.5f, ty - 1.5f, w, Align.center, false);
        game.fuenteUI.setColor(colorTexto);
        game.fuenteUI.draw(game.batch, texto, x, ty, w, Align.center, false);
        game.fuenteUI.setColor(1f, 1f, 1f, 1f);
    }
}
