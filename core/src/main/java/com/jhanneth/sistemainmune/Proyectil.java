package com.jhanneth.sistemainmune;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public class Proyectil {
    public Rectangle bounds;
    public float velocidad = 400f;
    public Direccion direccion;
    public TipoMunicion tipo;
    private Texture textura;
    public boolean activo = true;

    private float gradosRotacion = 0;

    public Proyectil(float x, float y, Direccion dir, TipoMunicion tipo, Texture textura) {
        this.bounds = new Rectangle(x, y, 24, 24);
        this.direccion = dir;
        this.tipo = tipo;
        this.textura = textura;

        // Calcular grados sabiendo que la imagen original mira a la DERECHA (0 grados)
        switch (dir) {
            case DERECHA: gradosRotacion = 0; break;
            case ARRIBA: gradosRotacion = 90; break;
            case IZQUIERDA: gradosRotacion = 180; break;
            case ABAJO: gradosRotacion = 270; break;
        }
    }

    public void actualizar(float delta) {
        switch (direccion) {
            case ARRIBA: bounds.y += velocidad * delta; break;
            case ABAJO: bounds.y -= velocidad * delta; break;
            case IZQUIERDA: bounds.x -= velocidad * delta; break;
            case DERECHA: bounds.x += velocidad * delta; break;
        }
    }

    public void dibujar(SpriteBatch batch) {
        if (activo) {
            // Dibuja con rotación basándose en el centro de la imagen
            batch.draw(textura, bounds.x, bounds.y, bounds.width/2, bounds.height/2,
                bounds.width, bounds.height, 1, 1, gradosRotacion,
                0, 0, textura.getWidth(), textura.getHeight(), false, false);
        }
    }
}
