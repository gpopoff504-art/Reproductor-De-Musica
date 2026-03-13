/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package spotiflow;

import java.io.Serializable;
/**
 *
 * @author gpopo
 */
public class Cancion implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String nombre;
    private String artista;
    private String duracion;
    private String genero;
    private String rutaArchivo;
    private byte[] imagenAlbum;
    
    public Cancion(String nombre, String artista, String duracion, String genero, String rutaArchivo, byte[] imagenAlbum) {
        this.nombre = nombre;
        this.artista = artista;
        this.duracion = duracion;
        this.genero = genero;
        this.rutaArchivo = rutaArchivo;
        this.imagenAlbum = imagenAlbum;
    }
    
    public String getNombre() {return nombre; }
    public String getArtista() {return artista; }
    public String getDuracion() {return duracion; }
    public String getGenero() {return genero; }
    public String getRutaArchivo() {return rutaArchivo; }
    public byte[] getImagenAlbum() {return imagenAlbum; }
    
    public void setNombre(String nombre) {this.nombre = nombre; }
    public void setArtista(String artista) {this.artista = artista; }
    public void setDuracion(String duracion) {this.duracion = duracion;}
    public void setGenero(String genero) {this.genero = genero; }
    public void setRutaArchivo (String ruta) {this.rutaArchivo = ruta; }
    public void setImagenAlbum(byte [] img) {this.imagenAlbum = img; }
    
    @Override
    public String toString() {
        return nombre + " - " + artista;
    }
        
}
