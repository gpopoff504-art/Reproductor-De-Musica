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
import java.nio.file.Files;
import javax.sound.sampled.*;
 
public class Agregarcanciondialog extends JDialog {
 
    private static final Color BG_DARK    = new Color(18, 18, 18);
    private static final Color BG_CARD    = new Color(40, 40, 40);
    private static final Color BG_INPUT   = new Color(58, 58, 58);
    private static final Color VERDE      = new Color(29, 185, 84);
    private static final Color TEXT_WHITE = new Color(255, 255, 255);
    private static final Color TEXT_GRAY  = new Color(179, 179, 179);
 
    private JTextField txtNombre, txtArtista, txtDuracion;
    private JComboBox<String> cmbGenero;
    private JTextField txtRutaAudio;
    private JLabel lblImagenPreview;
 
    private String  rutaAudioSeleccionada = null;
    private byte[]  imagenesBytes         = null;
    private boolean confirmado            = false;
 
    public Agregarcanciondialog(JFrame parent) {
        super(parent, "Agregar Cancion", true);
        setSize(480, 580);
        setLocationRelativeTo(parent);
        setResizable(false);
        setUndecorated(true);
        buildUI();
    }
 
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_DARK);
        root.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60), 1));
 
        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setBackground(BG_CARD);
        titleBar.setBorder(new EmptyBorder(12, 16, 12, 16));
 
        JLabel titulo = new JLabel("Agregar nueva cancion");
        titulo.setFont(new Font("Arial", Font.BOLD, 14));
        titulo.setForeground(TEXT_WHITE);
 
        JButton btnCerrar = new JButton("X");
        btnCerrar.setBackground(new Color(180, 60, 60));
        btnCerrar.setForeground(Color.WHITE);
        btnCerrar.setFont(new Font("Arial", Font.BOLD, 12));
        btnCerrar.setBorderPainted(false);
        btnCerrar.setFocusPainted(false);
        btnCerrar.setPreferredSize(new Dimension(30, 30));
        btnCerrar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCerrar.addActionListener(e -> dispose());
 
        titleBar.add(titulo,    BorderLayout.WEST);
        titleBar.add(btnCerrar, BorderLayout.EAST);
 
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(BG_DARK);
        form.setBorder(new EmptyBorder(16, 20, 10, 20));
 
        JPanel imgPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        imgPanel.setBackground(BG_DARK);
        lblImagenPreview = new JLabel("Sin imagen", JLabel.CENTER);
        lblImagenPreview.setPreferredSize(new Dimension(100, 100));
        lblImagenPreview.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80), 1));
        lblImagenPreview.setBackground(BG_INPUT);
        lblImagenPreview.setForeground(TEXT_GRAY);
        lblImagenPreview.setFont(new Font("Arial", Font.PLAIN, 11));
        lblImagenPreview.setOpaque(true);
        lblImagenPreview.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblImagenPreview.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { seleccionarImagen(); }
        });
        imgPanel.add(lblImagenPreview);
 
        JButton btnSelImg = makeSmallBtn("Seleccionar imagen");
        btnSelImg.addActionListener(e -> seleccionarImagen());
        JPanel btnImgPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnImgPanel.setBackground(BG_DARK);
        btnImgPanel.add(btnSelImg);
 
        txtNombre  = makeField("Nombre de la cancion");
        txtArtista = makeField("Artista");
 
        txtDuracion = makeField("Se detecta automaticamente");
        txtDuracion.setEditable(false);
 
        String[] generos = {"Pop","Rock","Reggaeton","Hip-Hop","Electronica",
                            "Salsa","Cumbia","Bachata","Clasica","Jazz","Otro"};
        cmbGenero = new JComboBox<>(generos);
        styleCombo(cmbGenero);
 
        txtRutaAudio = makeField("Selecciona un archivo");
        txtRutaAudio.setEditable(false);
        JButton btnSelAudio = makeSmallBtn("Examinar");
        btnSelAudio.addActionListener(e -> seleccionarAudio());
        JPanel audioRow = new JPanel(new BorderLayout(6, 0));
        audioRow.setBackground(BG_DARK);
        audioRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        audioRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        audioRow.add(txtRutaAudio, BorderLayout.CENTER);
        audioRow.add(btnSelAudio,  BorderLayout.EAST);
 
        form.add(imgPanel);
        form.add(btnImgPanel);
        form.add(Box.createVerticalStrut(10));
        form.add(makeLabel("Nombre *"));          form.add(txtNombre);   form.add(Box.createVerticalStrut(8));
        form.add(makeLabel("Artista *"));         form.add(txtArtista);  form.add(Box.createVerticalStrut(8));
        form.add(makeLabel("Duracion"));          form.add(txtDuracion); form.add(Box.createVerticalStrut(8));
        form.add(makeLabel("Genero"));            form.add(cmbGenero);   form.add(Box.createVerticalStrut(8));
        form.add(makeLabel("Archivo de audio *")); form.add(audioRow);
 
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(BG_DARK);
        JButton btnCancelar = makeBtn("Cancelar", BG_INPUT, TEXT_GRAY);
        btnCancelar.addActionListener(e -> dispose());
        JButton btnAgregar = makeBtn("Agregar", VERDE, Color.BLACK);
        btnAgregar.addActionListener(e -> confirmar());
        btnPanel.add(btnCancelar);
        btnPanel.add(btnAgregar);
 
        JScrollPane scroll = new JScrollPane(form);
        scroll.setBackground(BG_DARK);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG_DARK);
 
        root.add(titleBar, BorderLayout.NORTH);
        root.add(scroll,   BorderLayout.CENTER);
        root.add(btnPanel, BorderLayout.SOUTH);
        setContentPane(root);
    }
 
    private void seleccionarAudio() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Seleccionar archivo de audio");
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Archivos de audio (*.wav, *.aiff, *.au)", "wav", "aiff", "au"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File origen = fc.getSelectedFile();
 
            // Copiar el archivo a la carpeta songs/ del programa
            try {
                File carpeta = new File("songs");
                if (!carpeta.exists()) carpeta.mkdirs();
 
                File destino = new File("songs" + File.separator + origen.getName());
 
                // Si ya existe un archivo con ese nombre no copiar de nuevo
                if (!destino.exists()) {
                    Files.copy(origen.toPath(), destino.toPath());
                }
 
                // Guardar ruta relativa para que funcione en cualquier PC
                rutaAudioSeleccionada = destino.getPath();
            } catch (IOException ex) {
                // Si falla la copia usar ruta absoluta original
                rutaAudioSeleccionada = origen.getAbsolutePath();
                JOptionPane.showMessageDialog(this,
                    "No se pudo copiar el archivo, se usara la ruta original.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            }
 
            txtRutaAudio.setText(origen.getName());
 
            if (txtNombre.getText().trim().isEmpty()) {
                String nombre = origen.getName();
                if (nombre.contains(".")) nombre = nombre.substring(0, nombre.lastIndexOf('.'));
                txtNombre.setText(nombre);
            }
 
            // Detectar duracion automaticamente
            try {
                AudioInputStream ais = AudioSystem.getAudioInputStream(origen);
                AudioFormat fmt = ais.getFormat();
                long frames = ais.getFrameLength();
                if (frames > 0 && fmt.getFrameRate() > 0) {
                    long seg = (long)(frames / fmt.getFrameRate());
                    txtDuracion.setText(String.format("%d:%02d", seg / 60, seg % 60));
                } else {
                    txtDuracion.setText("0:00");
                }
                ais.close();
            } catch (Exception ex) {
                txtDuracion.setText("0:00");
            }
        }
    }
 
    private void seleccionarImagen() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Seleccionar imagen");
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Imagenes (*.jpg, *.jpeg, *.png)", "jpg", "jpeg", "png"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                imagenesBytes = Files.readAllBytes(fc.getSelectedFile().toPath());
                BufferedImage img = ImageIO.read(fc.getSelectedFile());
                if (img != null) {
                    Image scaled = img.getScaledInstance(100, 100, Image.SCALE_SMOOTH);
                    lblImagenPreview.setIcon(new ImageIcon(scaled));
                    lblImagenPreview.setText("");
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error al cargar la imagen.");
            }
        }
    }
 
    private void confirmar() {
        if (txtNombre.getText().trim().isEmpty())  { shake(txtNombre);  return; }
        if (txtArtista.getText().trim().isEmpty()) { shake(txtArtista); return; }
        if (rutaAudioSeleccionada == null) {
            JOptionPane.showMessageDialog(this, "Debes seleccionar un archivo de audio.",
                "Falta archivo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        confirmado = true;
        dispose();
    }
 
    public boolean isConfirmado() { return confirmado; }
 
    public Cancion getCancion() {
        if (!confirmado) return null;
        String dur = txtDuracion.getText().trim().isEmpty() ? "0:00" : txtDuracion.getText().trim();
        return new Cancion(
            txtNombre.getText().trim(),
            txtArtista.getText().trim(),
            dur,
            (String) cmbGenero.getSelectedItem(),
            rutaAudioSeleccionada,
            imagenesBytes
        );
    }
 
    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", Font.BOLD, 11));
        l.setForeground(TEXT_GRAY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
 
    private JTextField makeField(String placeholder) {
        JTextField f = new JTextField() {
            public void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    g.setColor(new Color(100, 100, 100));
                    g.setFont(getFont().deriveFont(Font.ITALIC));
                    g.drawString(placeholder, 8, getHeight() / 2 + 5);
                }
            }
        };
        f.setBackground(BG_INPUT);
        f.setForeground(TEXT_WHITE);
        f.setCaretColor(TEXT_WHITE);
        f.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 70, 70)),
            new EmptyBorder(6, 8, 6, 8)));
        f.setFont(new Font("Arial", Font.PLAIN, 12));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        return f;
    }
 
    private void styleCombo(JComboBox<String> c) {
        c.setBackground(BG_INPUT);
        c.setForeground(TEXT_WHITE);
        c.setFont(new Font("Arial", Font.PLAIN, 12));
        c.setBorder(BorderFactory.createLineBorder(new Color(70, 70, 70)));
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        ((JLabel) c.getRenderer()).setOpaque(true);
    }
 
    private JButton makeBtn(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFont(new Font("Arial", Font.BOLD, 12));
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8, 20, 8, 20));
        return b;
    }
 
    private JButton makeSmallBtn(String text) {
        JButton b = makeBtn(text, BG_INPUT, TEXT_GRAY);
        b.setFont(new Font("Arial", Font.PLAIN, 11));
        b.setBorder(new EmptyBorder(5, 10, 5, 10));
        return b;
    }
 
    private void shake(JComponent c) {
        c.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 80, 80), 2),
            new EmptyBorder(6, 8, 6, 8)));
        Timer t = new Timer(300, ev -> c.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 70, 70)),
            new EmptyBorder(6, 8, 6, 8))));
        t.setRepeats(false);
        t.start();
    }
}
