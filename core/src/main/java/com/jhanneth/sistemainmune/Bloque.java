package com.jhanneth.sistemainmune;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public class Bloque {
    public Rectangle bounds;
    private Texture textura;

    public Bloque(float x, float y, Texture textura) {
        // Los bloques serán de 64x64 píxeles
        this.bounds = new Rectangle(x, y, 64, 64);
        this.textura = textura;
    }

    public void dibujar(SpriteBatch batch) {
        batch.draw(textura, bounds.x, bounds.y, bounds.width, bounds.height);
    }
}
