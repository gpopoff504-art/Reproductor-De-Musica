/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package spotiflow;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author gpopo
 */
public class PlaylistManager {
    
    private static final String ARCHIVO_PLAYLIST = "data/playlist.dat";
    private List<Cancion> canciones;
    
    public PlaylistManager() {
        canciones = new ArrayList<>();
        cargarDesdeArchivoBinario();
    }
    
    public void agregarCancion (Cancion cancion) {
        canciones.add(cancion);
        guardarEnArchivoBinario();
    }
    
    public boolean eliminarCancion(int indice) {
        if (indice < 0 || indice >= canciones.size()) return false;
        canciones.remove(indice);
        guardarEnArchivoBinario();
        return true;
    }
    
    public Cancion obtenerCancion(int indice) {
        if(indice < 0 || indice >= canciones.size()) return null;
        return canciones.get(indice);
    }
    
    public List<Cancion> getCanciones() {
        return canciones;
    }
    
    public void guardarEnArchivoBinario() {
        File dir = new File("data");
        if(!dir.exists()) dir.mkdirs();
        
        try(ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARCHIVO_PLAYLIST))) {
            oos.writeObject(canciones);
        } catch (IOException e) {
            System.err.println("Error al guardar playlist binaria: " + e.getMessage());
        }
    }
    
    public int total() {
        return canciones.size();
    }

    // Si la ruta es absoluta y no existe, busca el archivo en songs/
    private void corregirRutas() {
        boolean cambio = false;
        for (Cancion c : canciones) {
            String ruta = c.getRutaArchivo();
            if (ruta == null) continue;

            File f = new File(ruta);
            if (!f.exists()) {
                String nombreArchivo = f.getName();
                File enSongs = new File("songs" + File.separator + nombreArchivo);
                if (enSongs.exists()) {
                    c.setRutaArchivo(enSongs.getPath());
                    cambio = true;
                }
            }
        }
        if (cambio) guardarEnArchivoBinario();
    }
    
    @SuppressWarnings("unchecked")
    public void cargarDesdeArchivoBinario() {
        File archivo = new File(ARCHIVO_PLAYLIST);
        if(!archivo.exists()) return;
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivo))) {
            canciones = (List<Cancion>) ois.readObject();
            corregirRutas();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error al cargar playlist binaria: " + e.getMessage());
            canciones = new ArrayList<>();
        }
    }
}
