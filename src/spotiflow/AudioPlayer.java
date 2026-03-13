/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package spotiflow;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

/**
 * 
 * @author gpopo
 */
public class AudioPlayer {

    public enum Estado { DETENIDO, REPRODUCIENDO, PAUSADO }

    private Clip     clip;
    private Estado   estado = Estado.DETENIDO;
    private long     posicionPausa = 0;
    private Runnable onFinish;

    public void cargar(String rutaArchivo) {
        detener();
        try {
            AudioInputStream ais = AudioSystem.getAudioInputStream(new File(rutaArchivo));
            AudioFormat formato  = ais.getFormat();

            AudioFormat pcm = new AudioFormat(
                    AudioFormat.Encoding.PCM_SIGNED,
                    formato.getSampleRate(), 16,
                    formato.getChannels(),
                    formato.getChannels() * 2,
                    formato.getSampleRate(), false);

            AudioInputStream pcmStream;
            try {
                pcmStream = AudioSystem.getAudioInputStream(pcm, ais);
            } catch (Exception e) {
                pcmStream = ais;
            }

            clip = AudioSystem.getClip();
            clip.open(pcmStream);

            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP
                        && estado == Estado.REPRODUCIENDO) {
                    estado = Estado.DETENIDO;
                    posicionPausa = 0;
                    if (onFinish != null) onFinish.run();
                }
            });

        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("No se pudo cargar el audio: " + e.getMessage());
            clip = null;
        }
    }

    public void play() {
        if (clip == null) return;
        clip.setMicrosecondPosition(posicionPausa);
        clip.start();
        estado = Estado.REPRODUCIENDO;
    }

    public void pause() {
        if (clip == null || estado != Estado.REPRODUCIENDO) return;
        posicionPausa = clip.getMicrosecondPosition();
        clip.stop();
        estado = Estado.PAUSADO;
    }

    public void detener() {
        if (clip != null) {
            clip.stop();
            clip.close();
            clip = null;
        }
        estado        = Estado.DETENIDO;
        posicionPausa = 0;
    }

    public Estado getEstado()   { return estado; }
    public boolean isPlaying()  { return estado == Estado.REPRODUCIENDO; }
    public boolean isPaused()   { return estado == Estado.PAUSADO; }

 
    public double getProgreso() {
        if (clip == null || clip.getMicrosecondLength() == 0) return 0;
        return (double) clip.getMicrosecondPosition() / clip.getMicrosecondLength();
    }

    public long getMicrosecondPosition() {
        return clip != null ? clip.getMicrosecondPosition() : 0;
    }

    public long getMicrosecondLength() {
        return clip != null ? clip.getMicrosecondLength() : 0;
    }

    public void setOnFinish(Runnable r) { this.onFinish = r; }
}
