package com.jhanneth.sistemainmune;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public class Enemigo {
    public Rectangle bounds;
    public TipoEnemigo tipo;
    public Texture textura;
    public float tiempoParaDuplicar;
    public float temporizadorDuplicacion = 0;

    private float velocidadX, velocidadY;

    public Enemigo(float x, float y, TipoEnemigo tipo, Texture textura, float tiempoParaDuplicar) {
        this.bounds = new Rectangle(x, y, 56, 56);
        this.tipo = tipo;
        this.textura = textura;
        this.tiempoParaDuplicar = tiempoParaDuplicar;
        this.velocidadX = velocidadAleatoria();
        this.velocidadY = velocidadAleatoria();
    }

    // Velocidad lenta pero nunca casi cero
    private float velocidadAleatoria() {
        float v = MathUtils.random(25f, 55f);
        return MathUtils.randomBoolean() ? v : -v;
    }

    public void actualizar(float delta, float ancho, float alto, Array<Bloque> bloques) {
        temporizadorDuplicacion += delta;

        // Eje X
        float ox = bounds.x;
        bounds.x += velocidadX * delta;
        for (Bloque b : bloques) {
            if (bounds.overlaps(b.bounds)) {
                bounds.x = ox;
                velocidadX = -velocidadX;
                break;
            }
        }

        // Eje Y
        float oy = bounds.y;
        bounds.y += velocidadY * delta;
        for (Bloque b : bloques) {
            if (bounds.overlaps(b.bounds)) {
                bounds.y = oy;
                velocidadY = -velocidadY;
                break;
            }
        }

        // Rebote en los bordes
        if (bounds.x <= 0) { bounds.x = 0; velocidadX = Math.abs(velocidadX); }
        if (bounds.x >= ancho - bounds.width) { bounds.x = ancho - bounds.width; velocidadX = -Math.abs(velocidadX); }
        if (bounds.y <= 0) { bounds.y = 0; velocidadY = Math.abs(velocidadY); }
        if (bounds.y >= alto - bounds.height) { bounds.y = alto - bounds.height; velocidadY = -Math.abs(velocidadY); }
    }

    public boolean debeDuplicarse() {
        if (temporizadorDuplicacion >= tiempoParaDuplicar) {
            temporizadorDuplicacion = 0;
            return true;
        }
        return false;
    }

    public void dibujar(SpriteBatch batch) {
        batch.draw(textura, bounds.x, bounds.y, bounds.width, bounds.height);
    }
}
