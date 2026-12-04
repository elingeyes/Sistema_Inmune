package com.jhanneth.sistemainmune;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

public class TanqueAmbulancia {
    public Rectangle bounds;
    public float velocidad = 220f;
    public Direccion direccionActual;
    public TipoMunicion municionActual;
    public float invulnerable = 0f;

    public int saludMaxima = 4;
    public int salud = 4;

    private Texture textura;

    public TanqueAmbulancia(float x, float y, Texture textura) {
        // LÍNEA 17 - AQUÍ SE REDUJO EL ANCHO UN 25% (De 96 a 72)
        this.bounds = new Rectangle(x, y, 72, 96);
        this.textura = textura;
        this.direccionActual = Direccion.DERECHA;
        this.municionActual = TipoMunicion.ANTIBIOTICO;
    }

    public void actualizar(float delta) {
        if (invulnerable > 0) invulnerable -= delta;
    }

    public void reiniciar(float x, float y) {
        bounds.x = x;
        bounds.y = y;
        direccionActual = Direccion.DERECHA;
        salud = saludMaxima; // Reiniciar salud al revivir
    }

    public void mover(Direccion dir, float delta) {
        this.direccionActual = dir;
        switch (dir) {
            case ARRIBA:    bounds.y += velocidad * delta; break;
            case ABAJO:     bounds.y -= velocidad * delta; break;
            case IZQUIERDA: bounds.x -= velocidad * delta; break;
            case DERECHA:   bounds.x += velocidad * delta; break;
        }
    }

    public void limitar(float ancho, float alto) {
        bounds.x = MathUtils.clamp(bounds.x, 0, ancho - bounds.width);
        bounds.y = MathUtils.clamp(bounds.y, 0, alto - bounds.height);
    }

    public void dibujar(SpriteBatch batch) {
        if (invulnerable > 0 && ((int) (invulnerable * 10)) % 2 == 0) return;

        float rotacion = 0;
        switch (direccionActual) {
            case ARRIBA:    rotacion = 0;   break;
            case IZQUIERDA: rotacion = 90;  break;
            case ABAJO:     rotacion = 180; break;
            case DERECHA:   rotacion = 270; break;
        }
        batch.draw(textura, bounds.x, bounds.y, bounds.width / 2, bounds.height / 2,
            bounds.width, bounds.height, 1, 1, rotacion,
            0, 0, textura.getWidth(), textura.getHeight(), false, false);
    }
}
