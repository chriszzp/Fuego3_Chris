import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Clase principal del simulador de fuego.
 * Configura e inicia la aplicación con controles interactivos.
 */
public class Main {
    // ═══════════════════════════════════════════════════════════
    // 🪟 CONFIGURACIÓN DE LA VENTANA (tamaño fijo)
    // ═══════════════════════════════════════════════════════════
    private static final int ANCHO_VENTANA = 600;   // ← Ancho de la ventana (sin contar bordes)
    private static final int ALTO_VENTANA = 400;    // ← Alto de la ventana (sin contar controles)

    // ═══════════════════════════════════════════════════════════
    // 🔥 CONFIGURACIÓN DEL FUEGO (tamaño y posición)
    // ═══════════════════════════════════════════════════════════
    private static final int ANCHO_FUEGO = 100;     // ← Ancho del fuego en píxeles
    private static final int ALTO_FUEGO = 100;      // ← Alto del fuego en píxeles
    private static final int FACTOR_ESCALA = 2;     // ← Multiplicador de tamaño visual

    // Posición inicial del fuego en la ventana
    private static final int POSICION_X = 0;        // ← Posición horizontal (0 = centrado)
    private static final int POSICION_Y = 20;       // ← Posición vertical (positivo = abajo, negativo = arriba)

    private static FireController controlador;
    private static FireView vista;
    private static JFrame ventana;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                crearYMostrarGUI();
            }
        });
    }

    /**
     * Crea e inicializa la interfaz gráfica
     */
    private static void crearYMostrarGUI() {
        // Crear ventana principal
        ventana = new JFrame("Simulador de Fuego Dinámico - Demoscene Effect");
        ventana.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        ventana.setLayout(new BorderLayout());

        // Crear controlador y vista
        controlador = new FireController(ANCHO_FUEGO, ALTO_FUEGO);
        vista = new FireView(controlador, FACTOR_ESCALA, ANCHO_VENTANA, ALTO_VENTANA, POSICION_X, POSICION_Y);
        controlador.setVista(vista);

        // Panel principal
        ventana.add(vista, BorderLayout.CENTER);

        // Panel de controles
        JPanel panelControles = crearPanelControles();
        ventana.add(panelControles, BorderLayout.SOUTH);


        // Configurar cierre de ventana
        ventana.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });

        // Ajustar tamaño y mostrar
        ventana.pack();
        ventana.setLocationRelativeTo(null);
        ventana.setResizable(false);
        ventana.setVisible(true);

        // Iniciar animación automáticamente
        controlador.iniciar();

        // Actualizar estado periódicamente
        iniciarActualizacionEstado();
    }

    /**
     * Crea el panel de controles con sliders
     */
    private static JPanel crearPanelControles() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(4, 1, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Control de frecuencia de chispas
        JPanel panelChispas = new JPanel(new BorderLayout());
        panelChispas.add(new JLabel("Frecuencia Chispas:"), BorderLayout.WEST);
        JSlider sliderChispas = new JSlider(0, 100, 30);
        sliderChispas.addChangeListener(e -> {
            double valor = sliderChispas.getValue() / 100.0;
            controlador.getModelo().setFrecuenciaChispas(valor);
        });
        panelChispas.add(sliderChispas, BorderLayout.CENTER);

        // Control de intensidad
        JPanel panelIntensidad = new JPanel(new BorderLayout());
        panelIntensidad.add(new JLabel("Intensidad Calor:"), BorderLayout.WEST);
        JSlider sliderIntensidad = new JSlider(50, 300, 150);
        sliderIntensidad.addChangeListener(e -> {
            double valor = sliderIntensidad.getValue() / 100.0;
            controlador.getModelo().setIntensidadCalor(valor);
        });
        panelIntensidad.add(sliderIntensidad, BorderLayout.CENTER);

        // Control de enfriamiento
        JPanel panelEnfriamiento = new JPanel(new BorderLayout());
        panelEnfriamiento.add(new JLabel("Enfriamiento:"), BorderLayout.WEST);
        JSlider sliderEnfriamiento = new JSlider(0, 500, 250);
        sliderEnfriamiento.addChangeListener(e -> {
            double valor = sliderEnfriamiento.getValue() / 100.0;
            controlador.getModelo().setTasaEnfriamiento(valor);
        });
        panelEnfriamiento.add(sliderEnfriamiento, BorderLayout.CENTER);

        // Control de convección
        JPanel panelConveccion = new JPanel(new BorderLayout());
        panelConveccion.add(new JLabel("Velocidad Convección:"), BorderLayout.WEST);
        JSlider sliderConveccion = new JSlider(1, 3, 1);
        sliderConveccion.addChangeListener(e -> {
            controlador.getModelo().setVelocidadConveccion(sliderConveccion.getValue());
        });
        panelConveccion.add(sliderConveccion, BorderLayout.CENTER);

        panel.add(panelChispas);
        panel.add(panelIntensidad);
        panel.add(panelEnfriamiento);
        panel.add(panelConveccion);

        return panel;
    }

    /**
     * Inicia un timer para actualizar la información de estado
     */
    private static void iniciarActualizacionEstado() {
        // Método vacío - ya no necesitamos actualizar estado
    }

    /**
     * Cierra la aplicación correctamente
     */
    private static void salir() {
        int respuesta = JOptionPane.showConfirmDialog(
            ventana,
            "¿Deseas salir del simulador de fuego?",
            "Confirmar salida",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (respuesta == JOptionPane.YES_OPTION) {
            controlador.detener();
            ventana.dispose();
            System.exit(0);
        }
    }
}

