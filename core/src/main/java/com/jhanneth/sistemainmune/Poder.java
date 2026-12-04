package com.jhanneth.sistemainmune;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

/** Ícono de la inyección: al recogerlo reduce los microbios a un tercio. */
public class Poder {
    /** Tamaño del ícono en píxeles (antes 64, ahora el doble). */
    public static final float TAMANO = 128f;

    public Rectangle bounds;
    public boolean activo = true;
    private Texture textura;
    private float tiempo = 0;

    public Poder(float x, float y, Texture textura) {
        this.bounds = new Rectangle(x, y, TAMANO, TAMANO);
        this.textura = textura;
    }

    public void actualizar(float delta) {
        tiempo += delta;
    }

    public void dibujar(SpriteBatch batch) {
        if (!activo) return;

        float onda = MathUtils.sin(tiempo * 5f);
        float escala = 1f + 0.10f * onda;
        float w = bounds.width * escala;
        float h = bounds.height * escala;
        float cx = bounds.x + bounds.width / 2f;
        float cy = bounds.y + bounds.height / 2f + 6f * MathUtils.sin(tiempo * 3f);

        // Halo verde que pulsa para que se note
        float hw = w * 1.4f, hh = h * 1.4f;
        batch.setColor(0.4f, 1f, 0.6f, 0.30f + 0.15f * onda);
        batch.draw(textura, cx - hw / 2f, cy - hh / 2f, hw, hh);

        batch.setColor(1f, 1f, 1f, 1f);
        batch.draw(textura, cx - w / 2f, cy - h / 2f, w, h);
    }
}
