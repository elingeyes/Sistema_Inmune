package com.jhanneth.sistemainmune;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ObjectMap;

public class GestorAudio implements Disposable {

    private static final String[] EXTENSIONES = {".ogg", ".mp3", ".wav"};
    // "poder" es opcional: si no existe AUDIO/poder.ogg (o .mp3/.wav) simplemente no suena.
    private static final String[] NOMBRES_SONIDOS = {
        "disparo", "muerte_virus", "muerte_bacteria", "muerte_hongo",
        "arma_incorrecta", "tanque_golpeado", "tanque_destruido",
        "nivel_completo", "game_over", "poder"};

    public float volumenMusica = 0.5f;
    public float volumenEfectos = 1f;

    private final ObjectMap<String, Sound> sonidos = new ObjectMap<>();
    private Music musica;
    private String musicaActual = "";

    public GestorAudio() {
        for (String nombre : NOMBRES_SONIDOS) {
            FileHandle f = buscar("AUDIO/" + nombre);
            if (f == null) {
                continue;
            }
            try {
                sonidos.put(nombre, Gdx.audio.newSound(f));
            } catch (Exception e) {
                Gdx.app.error("Audio", "No se pudo cargar " + f.path(), e);
            }
        }
    }

    private FileHandle buscar(String rutaSinExtension) {
        for (String ext : EXTENSIONES) {
            FileHandle f = Gdx.files.internal(rutaSinExtension + ext);
            if (f.exists()) return f;
        }
        return null;
    }

    public void sonido(String nombre) {
        Sound s = sonidos.get(nombre);
        if (s != null) {
            if (nombre.equals("arma_incorrecta")) {
                s.play(volumenEfectos * 0.5f);
            } else if (nombre.equals("tanque_golpeado")) {
                s.play(volumenEfectos * 0.5f); // Volumen a la mitad para el impacto del tanque
            } else {
                s.play(volumenEfectos);
            }
        }
    }

    public void musica(String rutaSinExtension) {
        if (musica != null && rutaSinExtension.equals(musicaActual)) return;
        detenerMusica();
        musicaActual = rutaSinExtension;

        FileHandle f = buscar(rutaSinExtension);
        if (f == null) return;

        try {
            musica = Gdx.audio.newMusic(f);
            musica.setLooping(true);
            musica.setVolume(volumenMusica);
            musica.play();
        } catch (Exception e) {
            musica = null;
        }
    }

    public void detenerMusica() {
        if (musica != null) {
            musica.stop();
            musica.dispose();
            musica = null;
        }
        musicaActual = "";
    }

    @Override
    public void dispose() {
        detenerMusica();
        for (Sound s : sonidos.values()) s.dispose();
        sonidos.clear();
    }
}
