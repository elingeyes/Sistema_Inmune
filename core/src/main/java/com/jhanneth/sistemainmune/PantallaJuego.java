package com.jhanneth.sistemainmune;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class PantallaJuego implements Screen {

    private static final float ANCHO = 1280f;
    private static final float ALTO = 720f;
    private static final int MAX_ENEMIGOS = 30;

    // La inyección aparece cuando la infección ya está muy avanzada (80% del máximo)
    private static final int UMBRAL_PODER = 24;
    private static final float COOLDOWN_PODER = 8f;

    // Sistema de puntaje
    private static final int PUNTOS_ACIERTO = 10;    // por microbio eliminado (se multiplica por el nivel)
    private static final int PENALIZACION_ERROR = 5; // por usar el medicamento equivocado
    private static final int PUNTOS_PODER = 50;      // por recoger la inyección
    private static final int BONO_NIVEL = 200;       // por completar el nivel (se multiplica por el nivel)
    private static final int BONO_VIDA = 50;         // por cada vida que sobra al terminar el nivel

    private static final int VIDAS_INICIALES = 3;
    private static final float TANQUE_X = 500f, TANQUE_Y = 300f;

    private static final float INCLINACION_BASE = 35f;
    private static final float ZONA_MUERTA = 8f;
    private static final float SIGNO_VERTICAL = 1f;
    private static final float SIGNO_HORIZONTAL = 1f;

    private static final float FUEGO_X = ANCHO - 150f, FUEGO_Y = 150f, FUEGO_R = 90f;
    private static final float ARMA_X = 120f, ARMA_R = 52f;
    private static final float[] ARMA_Y = {130f, 270f, 410f};
    private static final String[] ARMA_TXT = {"Antibiótico", "Antiviral", "Antimicótico"};
    private static final TipoMunicion[] ARMAS = {
        TipoMunicion.ANTIBIOTICO, TipoMunicion.ANTIVIRAL, TipoMunicion.ANTIMICOTICO};

    /** Círculo de color que crece y se desvanece (explosiones, golpes, aparición del poder). */
    private static class Efecto {
        final float x, y, duracion, radioMax, r, g, b;
        float t = 0;

        Efecto(float x, float y, float r, float g, float b, float duracion, float radioMax) {
            this.x = x; this.y = y;
            this.r = r; this.g = g; this.b = b;
            this.duracion = duracion;
            this.radioMax = radioMax;
        }
    }

    /** Texto que sube y se desvanece (por ejemplo "+10"). */
    private static class Flotante {
        static final float DURACION = 1f;
        final String texto;
        final float x, y, r, g, b;
        float t = 0;

        Flotante(String texto, float x, float y, float r, float g, float b) {
            this.texto = texto;
            this.x = x; this.y = y;
            this.r = r; this.g = g; this.b = b;
        }
    }

    private final JuegoBiologia game;
    private final OrthographicCamera camara = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(ANCHO, ALTO, camara);
    private final Vector3 toque = new Vector3();
    private final Array<Texture> texturasCargadas = new Array<>();

    private TanqueAmbulancia tanque;
    private Texture texCirculo;
    private Texture texTexturaBlanca;
    private Texture texTanqueVida;
    private Texture[] texBalas;
    private Texture[] texVirus, texBact, texHong;
    private Texture[] fondos, bloquesTex;
    private Texture fondoActual, bloqueActual;

    // Poder de la inyección
    private Texture texPoder;
    private Poder comodin;
    private float cooldownPoder = 0;
    private String mensajePoder = "";
    private float tiempoMensajePoder = 0;

    private final Array<Proyectil> proyectiles = new Array<>();
    private final Array<Enemigo> enemigos = new Array<>();
    private final Array<Bloque> bloques = new Array<>();
    private final Array<Efecto> efectos = new Array<>();
    private final Array<Flotante> flotantes = new Array<>();

    // Puntaje con el que empezó este nivel (para restaurarlo si se reintenta)
    private int puntajeInicioNivel = 0;
    private boolean recordRegistrado = false;

    private int nivelActual;
    private int vidas = VIDAS_INICIALES;
    private float tiempoGlobal = 0;
    private float reloj = 0;
    private float cooldownDisparo = 0;
    private boolean fuegoActivo = false;
    private final boolean[] oleada = new boolean[3];

    private int disparosEquivocados = 0;
    private boolean mostrarAlerta = false;
    private float tiempoAlerta = 0;

    private boolean gameOver = false;
    private float tiempoFin = 0;
    private String mensajeFin = "";

    private BitmapFont fuenteHud, fuenteChica, fuenteAlerta, fuenteMini;
    private Boton btnMenu;

    public PantallaJuego(JuegoBiologia game, int nivelInicial) {
        this.game = game;
        this.nivelActual = nivelInicial;
        create();
    }

    /** Carga todos los recursos de la pantalla y prepara el nivel. */
    private void create() {
        viewport.apply(true);

        puntajeInicioNivel = game.puntaje;

        fuenteHud = new BitmapFont();
        fuenteHud.getData().setScale(2f);

        fuenteChica = new BitmapFont();
        fuenteChica.getData().setScale(2.2f);

        fuenteAlerta = new BitmapFont();
        fuenteAlerta.getData().setScale(3f);

        fuenteMini = new BitmapFont();
        fuenteMini.getData().setScale(1.5f);

        btnMenu = new Boton("MENÚ", 900f, ALTO - 62f, 170f, 48f, new Color(0.2f, 0.4f, 0.8f, 1f));

        texCirculo = crearCirculo();
        texTexturaBlanca = crearTexturaBlanca();
        texTanqueVida = cargar("TANQUE/tanque1.png");

        // Imagen de la inyección (busca en assets/ y en assets/TANQUE/)
        texPoder = cargar(JuegoBiologia.ruta("inyeccion1.png"));

        texBalas = new Texture[]{
            cargar("TANQUE/bala_antibiotico.png"),
            cargar("TANQUE/bala_antiviral.png"),
            cargar("TANQUE/bala_antimicotico.png")};

        texVirus = new Texture[]{
            cargar("TANQUE/virus1.png"), cargar("TANQUE/virus2.png"), cargar("TANQUE/virus3.png")};
        texBact = new Texture[]{
            cargar("TANQUE/bacteria1.png"), cargar("TANQUE/bacteria2.png"), cargar("TANQUE/bacteria3.png")};
        texHong = new Texture[]{
            cargar("TANQUE/hongo1.png"), cargar("TANQUE/hongo2.png"), cargar("TANQUE/hongo3.png")};

        fondos = new Texture[]{
            cargar("TANQUE/fondo1.png"), cargar("TANQUE/fondo2.png"), cargar("TANQUE/fondo3.png")};
        bloquesTex = new Texture[]{
            cargar("TANQUE/bloque1.png"), cargar("TANQUE/bloque2.png"), cargar("TANQUE/bloque3.png")};

        tanque = new TanqueAmbulancia(TANQUE_X, TANQUE_Y, texTanqueVida);
        cargarNivel(nivelActual);
    }

    private Texture cargar(String ruta) {
        return cargar(Gdx.files.internal(ruta));
    }

    private Texture cargar(FileHandle archivo) {
        Texture t = new Texture(archivo);
        t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        texturasCargadas.add(t);
        return t;
    }

    private Texture crearCirculo() {
        Pixmap pm = new Pixmap(128, 128, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fillCircle(64, 64, 63);
        Texture t = new Texture(pm);
        t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pm.dispose();
        texturasCargadas.add(t);
        return t;
    }

    private Texture crearTexturaBlanca() {
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        Texture t = new Texture(pm);
        pm.dispose();
        texturasCargadas.add(t);
        return t;
    }

    private void cargarNivel(int nivel) {
        bloques.clear();
        enemigos.clear();
        proyectiles.clear();
        efectos.clear();
        flotantes.clear();

        comodin = null;
        cooldownPoder = 0;
        tiempoMensajePoder = 0;

        tiempoGlobal = 0;
        disparosEquivocados = 0;
        mostrarAlerta = false;
        for (int i = 0; i < oleada.length; i++) oleada[i] = false;

        fondoActual = fondos[nivel - 1];
        bloqueActual = bloquesTex[nivel - 1];
        int cantidadBloques = (nivel == 1) ? 8 : (nivel == 2) ? 12 : 20;

        tanque.reiniciar(TANQUE_X, TANQUE_Y);
        tanque.invulnerable = 1.5f;
        game.audio.musica("AUDIO/musica_nivel" + nivel);

        Rectangle[] prohibidas = {
            new Rectangle(ANCHO - 290, 0, 290, 290),
            new Rectangle(0, 40, 330, 460),
            new Rectangle(TANQUE_X - 40, TANQUE_Y - 40, 150, 150),
            new Rectangle(900, 540, 380, 180),
            new Rectangle(640, 0, 340, 150),
            new Rectangle(0, 540, 340, 180)
        };

        boolean primerBloqueColocado = false;
        while (!primerBloqueColocado && cantidadBloques > 0) {
            float bx = MathUtils.random(350f, 800f);
            float by = MathUtils.random(150f, 550f);
            Rectangle cand = new Rectangle(bx, by, 64, 64);
            boolean valido = true;
            for (Rectangle r : prohibidas) {
                if (cand.overlaps(r)) { valido = false; break; }
            }
            if (valido) {
                bloques.add(new Bloque(bx, by, bloqueActual));
                primerBloqueColocado = true;
            }
        }

        for (int i = 1; i < cantidadBloques; i++) {
            for (int intento = 0; intento < 500; intento++) {
                Bloque base = bloques.get(MathUtils.random(bloques.size - 1));
                int dir = MathUtils.random(4);
                float nx = base.bounds.x + (dir == 0 ? 64 : dir == 1 ? -64 : 0);
                float ny = base.bounds.y + (dir == 2 ? 64 : dir == 3 ? -64 : 0);
                Rectangle cand = new Rectangle(nx, ny, 64, 64);

                boolean valido = true;
                if (nx < 300 || nx > ANCHO - 300 || ny < 50 || ny > ALTO - 100) valido = false;

                if (valido) {
                    for (Rectangle r : prohibidas) if (cand.overlaps(r)) { valido = false; break; }
                }
                if (valido) {
                    for (Bloque b : bloques) if (cand.overlaps(b.bounds)) { valido = false; break; }
                }
                if (valido) {
                    bloques.add(new Bloque(nx, ny, bloqueActual));
                    break;
                }
            }
        }
    }

    @Override
    public void show() {}

    private void reiniciarNivelCompleto() {
        game.puntaje = puntajeInicioNivel; // al reintentar se vuelve al puntaje con que empezó el nivel
        game.setScreen(new PantallaIntermedia(game, nivelActual));
        dispose();
    }

    private void irAlMenu() {
        game.registrarRecord();
        game.setScreen(new PantallaInicio(game));
        dispose();
    }

    /** True si se tocó el botón MENÚ o se presionó "Atrás"/ESC. */
    private boolean menuPulsado() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.BACK) || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            return true;
        }
        if (Gdx.input.justTouched()) {
            for (int i = 0; i < 5; i++) {
                if (!Gdx.input.isTouched(i)) continue;
                toque.set(Gdx.input.getX(i), Gdx.input.getY(i), 0);
                viewport.unproject(toque);
                if (btnMenu.contiene(toque.x, toque.y)) return true;
            }
        }
        return false;
    }

    @Override
    public void render(float delta) {
        delta = Math.min(delta, 0.05f);
        reloj += delta;
        if (tiempoMensajePoder > 0) tiempoMensajePoder -= delta;

        // Botón para volver al menú principal
        if (menuPulsado()) {
            irAlMenu();
            return;
        }

        if (gameOver) {
            if (!recordRegistrado) {
                game.registrarRecord();
                recordRegistrado = true;
            }
            tiempoFin += delta;
            // Pequeña espera para no reintentar sin querer con el toque del botón FUEGO
            if (tiempoFin > 1f && (Gdx.input.justTouched() || Gdx.input.isKeyJustPressed(Input.Keys.ENTER))) {
                reiniciarNivelCompleto();
                return; // importante: no dibujar con texturas ya liberadas
            }
        } else if (mostrarAlerta) {
            tiempoAlerta += delta;
            if (tiempoAlerta > 3f) {
                mostrarAlerta = false;
                tiempoAlerta = 0;
                disparosEquivocados = 0;
            }
        } else {
            tiempoGlobal += delta;
            manejarEntradas(delta);
            gestionarOleadas();
            actualizarEntidades(delta);
            verificarColisiones();
            if (verificarCambioNivel()) return; // importante: no dibujar con texturas ya liberadas
        }

        actualizarEfectos(delta);
        actualizarFlotantes(delta);
        dibujar();
    }

    private Direccion leerInclinacion() {
        if (Gdx.app.getType() != Application.ApplicationType.Android) return null;
        float ax = Gdx.input.getAccelerometerX();
        float ay = Gdx.input.getAccelerometerY();
        float az = Gdx.input.getAccelerometerZ();

        if (Gdx.input.getRotation() == 270) {
            ax = -ax;
            ay = -ay;
        }

        float cabeceo = MathUtils.atan2(ax, (float) Math.sqrt(ay * ay + az * az)) * MathUtils.radiansToDegrees;
        float alabeo  = MathUtils.atan2(ay, (float) Math.sqrt(ax * ax + az * az)) * MathUtils.radiansToDegrees;

        float dV = (cabeceo - INCLINACION_BASE) * SIGNO_VERTICAL;
        float dH = alabeo * SIGNO_HORIZONTAL;

        if (Math.abs(dV) > Math.abs(dH)) {
            if (dV < -ZONA_MUERTA) return Direccion.ARRIBA;
            if (dV > ZONA_MUERTA) return Direccion.ABAJO;
        } else {
            if (dH > ZONA_MUERTA) return Direccion.DERECHA;
            if (dH < -ZONA_MUERTA) return Direccion.IZQUIERDA;
        }
        return null;
    }

    private void manejarEntradas(float delta) {
        boolean disparando = false;

        for (int i = 0; i < 5; i++) {
            if (!Gdx.input.isTouched(i)) continue;
            toque.set(Gdx.input.getX(i), Gdx.input.getY(i), 0);
            viewport.unproject(toque);
            float tx = toque.x, ty = toque.y;

            if (dist(tx, ty, FUEGO_X, FUEGO_Y) < FUEGO_R * 1.2f) {
                disparando = true;
            } else {
                for (int k = 0; k < ARMAS.length; k++) {
                    if (dist(tx, ty, ARMA_X, ARMA_Y[k]) < ARMA_R * 1.3f) {
                        tanque.municionActual = ARMAS[k];
                    }
                }
            }
        }

        Direccion dir = leerInclinacion();
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT))  dir = Direccion.IZQUIERDA;
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) dir = Direccion.DERECHA;
        if (Gdx.input.isKeyPressed(Input.Keys.UP))    dir = Direccion.ARRIBA;
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN))  dir = Direccion.ABAJO;
        if (Gdx.input.isKeyPressed(Input.Keys.SPACE)) disparando = true;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) tanque.municionActual = TipoMunicion.ANTIBIOTICO;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) tanque.municionActual = TipoMunicion.ANTIVIRAL;
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) tanque.municionActual = TipoMunicion.ANTIMICOTICO;

        if (dir != null) {
            float viejoX = tanque.bounds.x;
            float viejoY = tanque.bounds.y;
            tanque.mover(dir, delta);
            tanque.limitar(ANCHO, ALTO);
            for (Bloque b : bloques) {
                if (tanque.bounds.overlaps(b.bounds)) {
                    tanque.bounds.x = viejoX;
                    tanque.bounds.y = viejoY;
                    break;
                }
            }
        }

        fuegoActivo = disparando;
        cooldownDisparo -= delta;
        if (disparando && cooldownDisparo <= 0) {
            disparar();
            cooldownDisparo = 0.25f;
        }
    }

    private float dist(float x1, float y1, float x2, float y2) {
        float a = x1 - x2, b = y1 - y2;
        return (float) Math.sqrt(a * a + b * b);
    }

    private void disparar() {
        int idx = 0;
        for (int i = 0; i < ARMAS.length; i++) {
            if (ARMAS[i] == tanque.municionActual) idx = i;
        }
        float cx = tanque.bounds.x + tanque.bounds.width / 2f - 12;
        float cy = tanque.bounds.y + tanque.bounds.height / 2f - 12;
        proyectiles.add(new Proyectil(cx, cy, tanque.direccionActual, tanque.municionActual, texBalas[idx]));
        game.audio.sonido("disparo");
    }

    private void gestionarOleadas() {
        if (!oleada[0] && tiempoGlobal >= 3f) {
            oleada[0] = true;
            generar(TipoEnemigo.VIRUS, texVirus, 1150, 600, -70);
        }
        if (!oleada[1] && tiempoGlobal >= 7f) {
            oleada[1] = true;
            generar(TipoEnemigo.BACTERIA, texBact, 700, 40, 70);
        }
        if (!oleada[2] && tiempoGlobal >= 11f) {
            oleada[2] = true;
            generar(TipoEnemigo.HONGO, texHong, 40, 600, 70);
        }
    }

    private void generar(TipoEnemigo tipo, Texture[] texs, float x, float y, float desplazamientoX) {
        float tiempoDup = 8f - nivelActual;
        for (int i = 0; i < nivelActual; i++) {
            enemigos.add(new Enemigo(x + i * desplazamientoX, y, tipo, texs[i], tiempoDup));
        }
    }

    // ---------------------------------------------------------------- PODER: INYECCIÓN

    private void generarComodinPoder() {
        for (int intento = 0; intento < 100; intento++) {
            // El ícono mide 128x128: se deja margen para que no tape los controles ni el HUD
            float px = MathUtils.random(380f, ANCHO - 480f);
            float py = MathUtils.random(100f, ALTO - 200f);
            Rectangle cand = new Rectangle(px, py, Poder.TAMANO, Poder.TAMANO);
            if (cand.overlaps(tanque.bounds)) continue;
            boolean choca = false;
            for (Bloque b : bloques) {
                if (cand.overlaps(b.bounds)) { choca = true; break; }
            }
            if (!choca) {
                comodin = new Poder(px, py, texPoder);
                crearEfecto(px + Poder.TAMANO / 2f, py + Poder.TAMANO / 2f, 0.4f, 1f, 0.6f, 0.8f, 150f);
                return;
            }
        }
    }

    /** Reduce cada tipo de microbio (virus, bacterias, hongos) a un tercio de su cantidad. */
    private void aplicarInyeccion() {
        for (TipoEnemigo t : TipoEnemigo.values()) {
            Array<Enemigo> delTipo = new Array<>();
            for (Enemigo e : enemigos) {
                if (e.tipo == t) delTipo.add(e);
            }
            int conservar = Math.round(delTipo.size / 3f);
            delTipo.shuffle();
            for (int k = conservar; k < delTipo.size; k++) {
                Enemigo e = delTipo.get(k);
                crearEfecto(e.bounds.x + e.bounds.width / 2f, e.bounds.y + e.bounds.height / 2f,
                    0.5f, 1f, 0.7f, 0.6f, 60f);
                enemigos.removeValue(e, true);
            }
        }
    }

    // ---------------------------------------------------------------- EFECTOS

    private void crearEfecto(float x, float y, float r, float g, float b, float duracion, float radioMax) {
        efectos.add(new Efecto(x, y, r, g, b, duracion, radioMax));
    }

    private void efectoMuerte(Enemigo e) {
        float cx = e.bounds.x + e.bounds.width / 2f;
        float cy = e.bounds.y + e.bounds.height / 2f;
        switch (e.tipo) {
            case VIRUS:    crearEfecto(cx, cy, 0.4f, 1f, 0.4f, 0.45f, 55f); break;
            case BACTERIA: crearEfecto(cx, cy, 1f, 0.8f, 0.3f, 0.45f, 55f); break;
            default:       crearEfecto(cx, cy, 0.9f, 0.5f, 1f, 0.45f, 55f); break;
        }
    }

    private void crearFlotante(String texto, float x, float y, float r, float g, float b) {
        flotantes.add(new Flotante(texto, x, y, r, g, b));
    }

    private void actualizarFlotantes(float delta) {
        for (int i = flotantes.size - 1; i >= 0; i--) {
            Flotante f = flotantes.get(i);
            f.t += delta;
            if (f.t >= Flotante.DURACION) flotantes.removeIndex(i);
        }
    }

    private void actualizarEfectos(float delta) {
        for (int i = efectos.size - 1; i >= 0; i--) {
            Efecto f = efectos.get(i);
            f.t += delta;
            if (f.t >= f.duracion) efectos.removeIndex(i);
        }
    }

    // ---------------------------------------------------------------- LÓGICA

    private void actualizarEntidades(float delta) {
        tanque.actualizar(delta);

        for (int i = proyectiles.size - 1; i >= 0; i--) {
            Proyectil p = proyectiles.get(i);
            p.actualizar(delta);
            if (!p.activo || p.bounds.x < -50 || p.bounds.x > ANCHO + 50 || p.bounds.y < -50 || p.bounds.y > ALTO + 50) {
                proyectiles.removeIndex(i);
            }
        }

        Array<Enemigo> nuevos = new Array<>();
        for (int i = 0; i < enemigos.size; i++) {
            Enemigo e = enemigos.get(i);
            e.actualizar(delta, ANCHO, ALTO, bloques);
            if (e.debeDuplicarse() && enemigos.size + nuevos.size < MAX_ENEMIGOS) {
                nuevos.add(new Enemigo(e.bounds.x, e.bounds.y, e.tipo, e.textura, e.tiempoParaDuplicar));
            }
        }
        enemigos.addAll(nuevos);

        // --- La inyección aparece cuando la infección está a punto de ganar ---
        if (cooldownPoder > 0) cooldownPoder -= delta;
        if (comodin != null) comodin.actualizar(delta);
        if (comodin == null && cooldownPoder <= 0 && enemigos.size >= UMBRAL_PODER) {
            generarComodinPoder();
        }

        if (enemigos.size >= MAX_ENEMIGOS) {
            gameOver = true;
            mensajeFin = "¡La infección te superó!";
            game.audio.detenerMusica();
            game.audio.sonido("game_over");
        }
    }

    private boolean esCorrecto(TipoMunicion m, TipoEnemigo e) {
        return (m == TipoMunicion.ANTIVIRAL && e == TipoEnemigo.VIRUS)
            || (m == TipoMunicion.ANTIBIOTICO && e == TipoEnemigo.BACTERIA)
            || (m == TipoMunicion.ANTIMICOTICO && e == TipoEnemigo.HONGO);
    }

    private String sonidoMuerte(TipoEnemigo t) {
        switch (t) {
            case VIRUS:    return "muerte_virus";
            case BACTERIA: return "muerte_bacteria";
            default:       return "muerte_hongo";
        }
    }

    private void verificarColisiones() {

        // --- El tanque recoge la inyección ---
        if (comodin != null && comodin.activo && tanque.bounds.overlaps(comodin.bounds)) {
            comodin = null;
            cooldownPoder = COOLDOWN_PODER;
            aplicarInyeccion();
            crearEfecto(tanque.bounds.x + tanque.bounds.width / 2f,
                tanque.bounds.y + tanque.bounds.height / 2f, 0.4f, 1f, 0.6f, 0.9f, 140f);
            mensajePoder = "¡Inyección! Microbios reducidos a 1/3";
            game.sumarPuntos(PUNTOS_PODER);
            crearFlotante("+" + PUNTOS_PODER, tanque.bounds.x + tanque.bounds.width / 2f - 20f,
                tanque.bounds.y + tanque.bounds.height + 20f, 0.5f, 1f, 0.7f);
            tiempoMensajePoder = 2.5f;
            game.audio.sonido("poder");
        }

        for (int i = 0; i < proyectiles.size; i++) {
            Proyectil p = proyectiles.get(i);
            if (!p.activo) continue;

            for (Bloque b : bloques) {
                if (p.bounds.overlaps(b.bounds)) { p.activo = false; break; }
            }
            if (!p.activo) continue;

            for (int j = enemigos.size - 1; j >= 0; j--) {
                Enemigo e = enemigos.get(j);
                if (p.bounds.overlaps(e.bounds)) {
                    p.activo = false;
                    if (esCorrecto(p.tipo, e.tipo)) {
                        game.audio.sonido(sonidoMuerte(e.tipo));
                        int pts = PUNTOS_ACIERTO * nivelActual;
                        game.sumarPuntos(pts);
                        crearFlotante("+" + pts, e.bounds.x + e.bounds.width / 2f - 20f,
                            e.bounds.y + e.bounds.height + 10f, 0.5f, 1f, 0.5f);
                        efectoMuerte(e);
                        enemigos.removeIndex(j);
                    } else {
                        game.audio.sonido("arma_incorrecta");
                        game.sumarPuntos(-PENALIZACION_ERROR);
                        crearFlotante("-" + PENALIZACION_ERROR, e.bounds.x + e.bounds.width / 2f - 15f,
                            e.bounds.y + e.bounds.height + 10f, 1f, 0.35f, 0.35f);
                        crearEfecto(e.bounds.x + e.bounds.width / 2f, e.bounds.y + e.bounds.height / 2f,
                            1f, 0.2f, 0.2f, 0.3f, 35f);
                        disparosEquivocados++;
                        if (disparosEquivocados >= 3) mostrarAlerta = true;
                    }
                    break;
                }
            }
        }

        if (tanque.invulnerable <= 0) {
            for (int j = 0; j < enemigos.size; j++) {
                if (tanque.bounds.overlaps(enemigos.get(j).bounds)) {
                    tanque.salud--;
                    crearEfecto(tanque.bounds.x + tanque.bounds.width / 2f,
                        tanque.bounds.y + tanque.bounds.height / 2f, 1f, 0.2f, 0.2f, 0.5f, 70f);

                    if (tanque.salud <= 0) {
                        vidas--;
                        if (vidas <= 0) {
                            gameOver = true;
                            mensajeFin = "¡Tu tanque fue destruido!";
                            game.audio.detenerMusica();
                            game.audio.sonido("game_over");
                        } else {
                            game.audio.sonido("tanque_destruido");
                            tanque.salud = tanque.saludMaxima;
                            tanque.invulnerable = 3f;
                        }
                    } else {
                        game.audio.sonido("tanque_golpeado");
                        tanque.invulnerable = 1.5f;
                    }
                    break;
                }
            }
        }
    }

    /** Devuelve true si cambió de pantalla (en ese caso render() debe terminar sin dibujar). */
    private boolean verificarCambioNivel() {
        if (gameOver) return false;
        if (oleada[0] && oleada[1] && oleada[2] && enemigos.size == 0) {
            game.audio.sonido("nivel_completo");
            game.sumarPuntos(BONO_NIVEL * nivelActual + vidas * BONO_VIDA);
            game.registrarRecord();
            if (nivelActual == 3) {
                game.setScreen(new PantallaVictoria(game));
            } else {
                game.setScreen(new PantallaIntermedia(game, nivelActual + 1));
            }
            dispose();
            return true;
        }
        return false;
    }

    // ---------------------------------------------------------------- DIBUJO

    private void texto(BitmapFont f, String s, float x, float y, float w, int align, float r, float g, float b) {
        f.setColor(0f, 0f, 0f, 0.8f);
        f.draw(game.batch, s, x + 2, y - 2, w, align, false);
        f.setColor(r, g, b, 1f);
        f.draw(game.batch, s, x, y, w, align, false);
    }

    private void sombra(Rectangle b) {
        game.batch.setColor(0f, 0f, 0f, 0.25f);
        game.batch.draw(texCirculo, b.x + b.width * 0.05f, b.y - 6f, b.width * 0.9f, b.height * 0.3f);
        game.batch.setColor(1, 1, 1, 1);
    }

    private void dibujar() {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        game.batch.setProjectionMatrix(camara.combined);
        game.batch.begin();
        game.batch.setColor(1, 1, 1, 1);

        game.batch.draw(fondoActual, 0, 0, ANCHO, ALTO);

        if (comodin != null) comodin.dibujar(game.batch);
        game.batch.setColor(1, 1, 1, 1);

        for (Bloque b : bloques) b.dibujar(game.batch);
        for (Enemigo e : enemigos) sombra(e.bounds);
        for (Enemigo e : enemigos) e.dibujar(game.batch);
        for (Proyectil p : proyectiles) p.dibujar(game.batch);

        sombra(tanque.bounds);
        tanque.dibujar(game.batch);
        dibujarEfectos();
        dibujarFlotantes();
        dibujarBarraSalud();

        // Parpadeo rojo cuando la infección está a punto de ganar
        if (!gameOver && enemigos.size >= UMBRAL_PODER) {
            game.batch.setColor(1f, 0f, 0f, 0.07f + 0.06f * MathUtils.sin(reloj * 6f));
            game.batch.draw(texTexturaBlanca, 0, 0, ANCHO, ALTO);
            game.batch.setColor(1, 1, 1, 1);
        }

        dibujarControles();
        dibujarHud();

        if (mostrarAlerta) {
            game.batch.setColor(0f, 0f, 0f, 0.55f);
            game.batch.draw(texTexturaBlanca, 0, ALTO / 2f - 20f, ANCHO, 80f);
            game.batch.setColor(1, 1, 1, 1);
            fuenteAlerta.setColor(1, 0.2f, 0.2f, 1);
            fuenteAlerta.draw(game.batch, "¡Utilice el medicamento adecuado!", 0, ALTO / 2f + 40, ANCHO, Align.center, false);
        }

        if (gameOver) {
            game.batch.setColor(0f, 0f, 0f, 0.6f);
            game.batch.draw(texTexturaBlanca, 0, 0, ANCHO, ALTO);
            game.batch.setColor(1, 1, 1, 1);
            fuenteAlerta.setColor(1, 0.3f, 0.3f, 1);
            fuenteAlerta.draw(game.batch, mensajeFin, 0, ALTO / 2f + 60, ANCHO, Align.center, false);
            texto(fuenteHud, "Puntaje: " + game.puntaje + "     Récord: " + game.record,
                0, ALTO / 2f - 80f, ANCHO, Align.center, 1f, 0.95f, 0.5f);
            if (tiempoFin > 1f) {
                fuenteHud.setColor(1, 1, 1, 0.65f + 0.35f * MathUtils.sin(reloj * 4f));
                fuenteHud.draw(game.batch, "Toca la pantalla para reintentar el nivel", 0, ALTO / 2f - 20, ANCHO, Align.center, false);
            }
        }

        // El botón MENÚ siempre queda por encima de todo
        btnMenu.dibujar(game);

        game.batch.setColor(1, 1, 1, 1);
        game.batch.end();
    }

    private void dibujarFlotantes() {
        for (Flotante f : flotantes) {
            float p = f.t / Flotante.DURACION;
            float alpha = 1f - p;
            float y = f.y + 70f * p;
            fuenteHud.setColor(0f, 0f, 0f, alpha * 0.8f);
            fuenteHud.draw(game.batch, f.texto, f.x + 2, y - 2);
            fuenteHud.setColor(f.r, f.g, f.b, alpha);
            fuenteHud.draw(game.batch, f.texto, f.x, y);
        }
        fuenteHud.setColor(1f, 1f, 1f, 1f);
    }

    private void dibujarEfectos() {
        for (Efecto f : efectos) {
            float p = f.t / f.duracion;
            float radio = f.radioMax * (0.3f + 0.7f * p);
            game.batch.setColor(f.r, f.g, f.b, (1f - p) * 0.7f);
            circulo(0f + f.x, f.y, radio);
        }
        game.batch.setColor(1, 1, 1, 1);
    }

    private void dibujarHud() {
        // Franja oscura superior para que se lea bien
        game.batch.setColor(0f, 0f, 0f, 0.4f);
        game.batch.draw(texTexturaBlanca, 0, ALTO - 64f, ANCHO, 64f);
        game.batch.setColor(1, 1, 1, 1);

        texto(fuenteMini, "Nivel " + nivelActual, 20f, ALTO - 10f, 300f, Align.left, 1f, 1f, 1f);
        texto(fuenteHud, "Puntaje: " + game.puntaje, 20f, ALTO - 30f, 400f, Align.left, 1f, 0.95f, 0.5f);

        // Barra de infección
        float bx = 500f, by = ALTO - 52f, bw = 340f, bh = 30f;
        float ratio = MathUtils.clamp(enemigos.size / (float) MAX_ENEMIGOS, 0f, 1f);

        game.batch.setColor(1f, 1f, 1f, 0.9f);
        game.batch.draw(texTexturaBlanca, bx - 3, by - 3, bw + 6, bh + 6);
        game.batch.setColor(0.1f, 0.1f, 0.1f, 1f);
        game.batch.draw(texTexturaBlanca, bx, by, bw, bh);
        game.batch.setColor(Math.min(1f, ratio * 2f), Math.min(1f, (1f - ratio) * 2f), 0.1f, 1f);
        game.batch.draw(texTexturaBlanca, bx, by, bw * ratio, bh);
        // Marca del punto en que aparece la inyección
        game.batch.setColor(1f, 1f, 1f, 0.9f);
        game.batch.draw(texTexturaBlanca, bx + bw * UMBRAL_PODER / (float) MAX_ENEMIGOS - 1.5f, by, 3f, bh);
        game.batch.setColor(1, 1, 1, 1);

        texto(fuenteMini, "Infección " + enemigos.size + "/" + MAX_ENEMIGOS,
            bx, by + bh / 2f + fuenteMini.getCapHeight() / 2f, bw, Align.center, 1f, 1f, 1f);

        // Vidas
        for (int i = 0; i < vidas; i++) {
            game.batch.draw(texTanqueVida, ANCHO - 60 - (i * 45), ALTO - 50, 36, 36);
        }

        // Aviso para atrapar la inyección
        if (comodin != null && comodin.activo && !gameOver) {
            float a = 0.6f + 0.4f * MathUtils.sin(reloj * 6f);
            fuenteHud.setColor(0f, 0f, 0f, 0.8f);
            fuenteHud.draw(game.batch, "¡PELIGRO! Atrapa la inyección", 2, ALTO - 72f, ANCHO, Align.center, false);
            fuenteHud.setColor(1f, 0.4f, 0.4f, a);
            fuenteHud.draw(game.batch, "¡PELIGRO! Atrapa la inyección", 0, ALTO - 70f, ANCHO, Align.center, false);
        }

        // Mensaje al usar la inyección
        if (tiempoMensajePoder > 0) {
            texto(fuenteHud, mensajePoder, 0, ALTO / 2f + 140f, ANCHO, Align.center, 0.5f, 1f, 0.6f);
        }
    }

    private void dibujarBarraSalud() {
        if (gameOver) return;
        float anchoBarra = tanque.bounds.width;
        float altoBarra = 8f;
        float proporcionSalud = (float) tanque.salud / tanque.saludMaxima;

        game.batch.setColor(1, 0, 0, 1);
        game.batch.draw(texTexturaBlanca, tanque.bounds.x, tanque.bounds.y + tanque.bounds.height + 5, anchoBarra, altoBarra);
        game.batch.setColor(0, 1, 0, 1);
        game.batch.draw(texTexturaBlanca, tanque.bounds.x, tanque.bounds.y + tanque.bounds.height + 5, anchoBarra * proporcionSalud, altoBarra);
        game.batch.setColor(1, 1, 1, 1);
    }

    private void circulo(float cx, float cy, float r) {
        game.batch.draw(texCirculo, cx - r, cy - r, r * 2, r * 2);
    }

    private void dibujarControles() {
        // Botón de fuego (se ilumina al disparar)
        game.batch.setColor(1, 0.2f, 0.2f, fuegoActivo ? 0.75f : 0.45f);
        circulo(FUEGO_X, FUEGO_Y, fuegoActivo ? FUEGO_R * 1.05f : FUEGO_R);
        game.batch.setColor(1, 1, 1, 1);
        texto(fuenteHud, "FUEGO", FUEGO_X - FUEGO_R, FUEGO_Y + 12, FUEGO_R * 2, Align.center, 1f, 1f, 1f);

        for (int k = 0; k < ARMAS.length; k++) {
            boolean activa = (tanque.municionActual == ARMAS[k]);

            // Aro blanco alrededor del arma seleccionada
            if (activa) {
                game.batch.setColor(1f, 1f, 0.4f, 0.9f);
                circulo(ARMA_X, ARMA_Y[k], ARMA_R + 5f);
            }
            game.batch.setColor(0f, 0f, 0f, activa ? 0.55f : 0.35f);
            circulo(ARMA_X, ARMA_Y[k], ARMA_R);
            game.batch.setColor(1, 1, 1, activa ? 0.35f : 0.15f);
            circulo(ARMA_X, ARMA_Y[k], ARMA_R);

            game.batch.setColor(1, 1, 1, activa ? 1f : 0.6f);
            game.batch.draw(texBalas[k], ARMA_X - 34, ARMA_Y[k] - 17, 68, 34);
            game.batch.setColor(1, 1, 1, 1);

            if (activa) {
                texto(fuenteChica, ARMA_TXT[k], ARMA_X + ARMA_R + 20, ARMA_Y[k] + 15, 300, Align.left, 1f, 1f, 0.4f);
            } else {
                texto(fuenteChica, ARMA_TXT[k], ARMA_X + ARMA_R + 20, ARMA_Y[k] + 15, 300, Align.left, 0.8f, 0.8f, 0.8f);
            }
        }
        game.batch.setColor(1, 1, 1, 1);
    }

    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        for (Texture t : texturasCargadas) t.dispose();
        fuenteHud.dispose();
        fuenteChica.dispose();
        fuenteAlerta.dispose();
        fuenteMini.dispose();
    }
}
