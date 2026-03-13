/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package spotiflow;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;
import java.util.List;

/**
 * @author gpopo
 */
public class Mainwindow extends JFrame {

    private static final Color BG_DARK   = new Color(26, 26, 26);
    private static final Color BG_BLACK  = new Color(17, 17, 17);
    private static final Color BG_ROW    = new Color(34, 34, 34);
    private static final Color BG_BTN    = new Color(51, 51, 51);
    private static final Color VERDE     = new Color(29, 185, 84);
    private static final Color TEXT_W    = new Color(255, 255, 255);
    private static final Color TEXT_GRAY = new Color(170, 170, 170);
    private static final Color TEXT_DARK = new Color(110, 110, 110);
    private static final Color BORDER    = new Color(60, 60, 60);

    private JLabel       lblAlbumArt, lblSongName, lblArtist, lblGenero;
    private JLabel       lblTiempoActual, lblTiempoDuracion, lblEstado;
    private JProgressBar progressBar;
    private JButton      btnPlay, btnPause, btnStop, btnAdd, btnRemove;
    private JPanel       playlistPanel;

    private PlaylistManager playlist     = new PlaylistManager();
    private AudioPlayer     player       = new AudioPlayer();
    private int             indiceActual = -1;
    private Timer           progressTimer;

    public Mainwindow() {
        super("SpotiFlow");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(440, 560);
        setResizable(false);
        setLocationRelativeTo(null);
        buildUI();
        setupProgressTimer();
        refrescarPlaylist();
        setVisible(true);
    }

    private void buildUI() {
        JPanel main = new JPanel();
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.setBackground(BG_DARK);
        main.setBorder(new EmptyBorder(12, 12, 12, 12));

        main.add(buildInfoPanel());
        main.add(Box.createVerticalStrut(10));
        main.add(buildProgressPanel());
        main.add(Box.createVerticalStrut(8));
        main.add(buildControlsPanel());
        main.add(Box.createVerticalStrut(10));
        main.add(buildPlaylistPanel());
        main.add(Box.createVerticalStrut(8));
        main.add(buildEstadoPanel());

        setContentPane(main);
    }

    // Portada + info cancion
    private JPanel buildInfoPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setBackground(BG_BLACK);
        p.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            new EmptyBorder(10, 10, 10, 10)));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));

        lblAlbumArt = new JLabel("Sin imagen", JLabel.CENTER);
        lblAlbumArt.setPreferredSize(new Dimension(50, 50));
        lblAlbumArt.setOpaque(true);
        lblAlbumArt.setBackground(new Color(80, 80, 80));
        lblAlbumArt.setForeground(new Color(150, 150, 150));
        lblAlbumArt.setFont(new Font("Arial", Font.PLAIN, 9));
        lblAlbumArt.setBorder(BorderFactory.createLineBorder(BORDER, 1));

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(BG_BLACK);

        lblSongName = new JLabel("Selecciona una cancion");
        lblSongName.setFont(new Font("Arial", Font.BOLD, 14));
        lblSongName.setForeground(TEXT_W);

        lblArtist = new JLabel("-");
        lblArtist.setFont(new Font("Arial", Font.PLAIN, 12));
        lblArtist.setForeground(TEXT_GRAY);

        lblGenero = new JLabel("");
        lblGenero.setFont(new Font("Arial", Font.PLAIN, 11));
        lblGenero.setForeground(TEXT_DARK);

        info.add(lblSongName);
        info.add(Box.createVerticalStrut(2));
        info.add(lblArtist);
        info.add(lblGenero);

        p.add(lblAlbumArt, BorderLayout.WEST);
        p.add(info,        BorderLayout.CENTER);
        return p;
    }

    // Barra de progreso
    private JPanel buildProgressPanel() {
        JPanel p = new JPanel(new BorderLayout(6, 0));
        p.setBackground(BG_DARK);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        lblTiempoActual   = new JLabel("0:00");
        lblTiempoDuracion = new JLabel("0:00");
        lblTiempoActual.setFont(new Font("Arial", Font.PLAIN, 11));
        lblTiempoDuracion.setFont(new Font("Arial", Font.PLAIN, 11));
        lblTiempoActual.setForeground(TEXT_DARK);
        lblTiempoDuracion.setForeground(TEXT_DARK);

        progressBar = new JProgressBar(0, 1000);
        progressBar.setValue(0);
        progressBar.setForeground(VERDE);
        progressBar.setBackground(new Color(68, 68, 68));
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(0, 5));

        p.add(lblTiempoActual,   BorderLayout.WEST);
        p.add(progressBar,       BorderLayout.CENTER);
        p.add(lblTiempoDuracion, BorderLayout.EAST);
        return p;
    }

    // Botones Play Pause Stop
    private JPanel buildControlsPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        p.setBackground(BG_DARK);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        btnStop  = makeBtn("Stop",  BG_BTN, TEXT_GRAY);
        btnPlay  = makeBtn("Play",  VERDE,  Color.BLACK);
        btnPause = makeBtn("Pause", BG_BTN, TEXT_GRAY);

        btnStop.addActionListener(e  -> accionStop());
        btnPlay.addActionListener(e  -> accionPlay());
        btnPause.addActionListener(e -> accionPause());

        p.add(btnStop);
        p.add(btnPlay);
        p.add(btnPause);
        return p;
    }

    // Lista de canciones
    private JPanel buildPlaylistPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_DARK);
        wrapper.setBorder(BorderFactory.createLineBorder(BORDER, 1));

        // Header con botones
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_BLACK);
        header.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, BORDER),
            new EmptyBorder(6, 10, 6, 10)));

        JLabel lbl = new JLabel("LISTA");
        lbl.setFont(new Font("Arial", Font.BOLD, 11));
        lbl.setForeground(TEXT_DARK);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btns.setBackground(BG_BLACK);

        btnAdd    = makeBtn("Agregar",  VERDE,  Color.BLACK);
        btnRemove = makeBtn("Eliminar", BG_BTN, TEXT_GRAY);
        btnAdd.addActionListener(e    -> agregarCancion());
        btnRemove.addActionListener(e -> eliminarCancion());

        btns.add(btnAdd);
        btns.add(btnRemove);

        header.add(lbl,  BorderLayout.WEST);
        header.add(btns, BorderLayout.EAST);

        playlistPanel = new JPanel();
        playlistPanel.setLayout(new BoxLayout(playlistPanel, BoxLayout.Y_AXIS));
        playlistPanel.setBackground(BG_DARK);

        JScrollPane scroll = new JScrollPane(playlistPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG_DARK);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setPreferredSize(new Dimension(0, 200));

        wrapper.add(header, BorderLayout.NORTH);
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    // Estado abajo
    private JPanel buildEstadoPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER));
        p.setBackground(BG_DARK);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        lblEstado = new JLabel("Detenido");
        lblEstado.setFont(new Font("Arial", Font.PLAIN, 11));
        lblEstado.setForeground(TEXT_DARK);

        p.add(lblEstado);
        return p;
    }

    // ── Logica ────────────────────────────────────────────────

    private void accionPlay() {
        if (indiceActual < 0) {
            if (playlist.total() > 0) { cargarCancion(0); player.play(); }
            else return;
        } else if (player.isPaused()) {
            player.play();
        } else if (!player.isPlaying()) {
            cargarCancion(indiceActual);
            player.play();
        }
        actualizarEstado();
    }

    private void accionPause() {
        if (player.isPlaying()) { player.pause(); actualizarEstado(); }
    }

    private void accionStop() {
        player.detener();
        progressBar.setValue(0);
        lblTiempoActual.setText("0:00");
        actualizarEstado();
    }

    private void cargarCancion(int indice) {
        if (indice < 0 || indice >= playlist.total()) return;
        Cancion c = playlist.obtenerCancion(indice);
        indiceActual = indice;

        player.detener();
        player.cargar(c.getRutaArchivo());
        player.setOnFinish(() -> SwingUtilities.invokeLater(() -> {
            progressBar.setValue(0);
            lblTiempoActual.setText("0:00");
            actualizarEstado();
        }));

        // Info cancion
        lblSongName.setText(c.getNombre());
        lblArtist.setText(c.getArtista());
        lblGenero.setText(c.getGenero() + " - " + c.getDuracion());
        lblTiempoDuracion.setText(c.getDuracion());

        // Imagen
        ImageIcon icon = cargarImagen(c.getImagenAlbum(), 50, 50);
        if (icon != null) { lblAlbumArt.setIcon(icon); lblAlbumArt.setText(""); }
        else              { lblAlbumArt.setIcon(null);  lblAlbumArt.setText("Sin imagen"); }

        actualizarEstado();
        refrescarPlaylist();
    }

    private void agregarCancion() {
        Agregarcanciondialog dlg = new Agregarcanciondialog(this);
        dlg.setVisible(true);
        if (dlg.isConfirmado()) {
            playlist.agregarCancion(dlg.getCancion());
            refrescarPlaylist();
        }
    }

    private void eliminarCancion() {
        if (indiceActual < 0) return;
        String nombre = playlist.obtenerCancion(indiceActual).getNombre();
        int ok = JOptionPane.showConfirmDialog(this,
            "Eliminar \"" + nombre + "\"?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        player.detener();
        progressBar.setValue(0);
        playlist.eliminarCancion(indiceActual);
        indiceActual = -1;

        lblSongName.setText("Selecciona una cancion");
        lblArtist.setText("-");
        lblGenero.setText("");
        lblAlbumArt.setIcon(null);
        lblAlbumArt.setText("Sin imagen");

        refrescarPlaylist();
        actualizarEstado();
    }

    private void refrescarPlaylist() {
        playlistPanel.removeAll();
        List<Cancion> canciones = playlist.getCanciones();

        if (canciones.isEmpty()) {
            JLabel empty = new JLabel("  No hay canciones. Pulsa Agregar");
            empty.setFont(new Font("Arial", Font.ITALIC, 12));
            empty.setForeground(TEXT_DARK);
            empty.setBorder(new EmptyBorder(10, 10, 0, 0));
            playlistPanel.add(empty);
        } else {
            for (int i = 0; i < canciones.size(); i++) {
                playlistPanel.add(crearFila(canciones.get(i), i));
            }
        }

        playlistPanel.revalidate();
        playlistPanel.repaint();
    }

    private JPanel crearFila(Cancion c, int idx) {
        boolean activa = idx == indiceActual;

        JPanel row = new JPanel(new BorderLayout(0, 0));
        row.setBackground(activa ? BG_ROW : BG_DARK);
        row.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, new Color(40, 40, 40)),
            new EmptyBorder(7, 10, 7, 10)));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel nombre = new JLabel((activa ? ">> " : "   ") + c.getNombre());
        nombre.setFont(new Font("Arial", Font.BOLD, 12));
        nombre.setForeground(activa ? VERDE : TEXT_W);

        JLabel sub = new JLabel("   " + c.getArtista() + " - " + c.getGenero());
        sub.setFont(new Font("Arial", Font.PLAIN, 11));
        sub.setForeground(TEXT_GRAY);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        info.add(nombre);
        info.add(sub);

        JLabel dur = new JLabel(c.getDuracion());
        dur.setFont(new Font("Arial", Font.PLAIN, 11));
        dur.setForeground(TEXT_DARK);

        row.add(info, BorderLayout.CENTER);
        row.add(dur,  BorderLayout.EAST);

        row.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (!activa) row.setBackground(new Color(40, 40, 40));
            }
            public void mouseExited(MouseEvent e) {
                row.setBackground(activa ? BG_ROW : BG_DARK);
            }
            public void mouseClicked(MouseEvent e) {
                cargarCancion(idx);
                if (e.getClickCount() == 2) { player.play(); actualizarEstado(); }
            }
        });

        return row;
    }

    private void setupProgressTimer() {
        progressTimer = new Timer(500, e -> {
            if (player.isPlaying()) {
                long pos = player.getMicrosecondPosition();
                long dur = player.getMicrosecondLength();
                if (dur > 0) {
                    progressBar.setValue((int)(pos * 1000 / dur));
                    lblTiempoActual.setText(formatTime(pos / 1_000_000));
                    lblTiempoDuracion.setText(formatTime(dur / 1_000_000));
                }
            }
        });
        progressTimer.start();
    }

    private String formatTime(long s) {
        return String.format("%d:%02d", s / 60, s % 60);
    }

    private void actualizarEstado() {
        boolean playing = player.isPlaying();
        boolean paused  = player.isPaused();

        btnPlay.setBackground(playing ? BG_BTN : VERDE);
        btnPlay.setForeground(playing ? TEXT_GRAY : Color.BLACK);
        btnPause.setBackground(playing ? VERDE : BG_BTN);
        btnPause.setForeground(playing ? Color.BLACK : TEXT_GRAY);

        if (playing)      { lblEstado.setText("Reproduciendo"); lblEstado.setForeground(VERDE); }
        else if (paused)  { lblEstado.setText("Pausado");       lblEstado.setForeground(TEXT_GRAY); }
        else              { lblEstado.setText("Detenido");      lblEstado.setForeground(TEXT_DARK); }
    }

    private ImageIcon cargarImagen(byte[] bytes, int w, int h) {
        if (bytes == null || bytes.length == 0) return null;
        try {
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(bytes));
            if (img != null)
                return new ImageIcon(img.getScaledInstance(w, h, Image.SCALE_SMOOTH));
        } catch (IOException e) { /* ignore */ }
        return null;
    }

    private JButton makeBtn(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFont(new Font("Arial", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(6, 16, 6, 16));
        return b;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            UIManager.put("Panel.background",             new Color(26, 26, 26));
            UIManager.put("OptionPane.background",        new Color(40, 40, 40));
            UIManager.put("OptionPane.messageForeground", Color.WHITE);
            UIManager.put("Button.background",            new Color(51, 51, 51));
            UIManager.put("Button.foreground",            Color.WHITE);
            UIManager.put("Label.foreground",             Color.WHITE);
            UIManager.put("TextField.background",         new Color(51, 51, 51));
            UIManager.put("TextField.foreground",         Color.WHITE);
            UIManager.put("TextField.caretForeground",    Color.WHITE);
            UIManager.put("ComboBox.background",          new Color(51, 51, 51));
            UIManager.put("ComboBox.foreground",          Color.WHITE);
            UIManager.put("ScrollBar.background",         new Color(26, 26, 26));
            UIManager.put("ScrollBar.thumb",              new Color(70, 70, 70));
        } catch (Exception e) { /* ignore */ }

        SwingUtilities.invokeLater(Mainwindow::new);
    }
}