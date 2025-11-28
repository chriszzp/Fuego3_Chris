import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.File;
import java.io.IOException;

/**
 * Vista del simulador de fuego.
 * Renderiza el efecto usando BufferedImage con acceso directo al buffer de pixels.
 * Soporta imagen de fondo y posicionamiento del fuego.
 */
public class FireView extends JPanel {
    private final FireController controlador;
    private final BufferedImage imagenFuego;
    private final int[] datosImagen;
    private final int factorEscala;

    // Imagen de fondo (chimenea)
    private BufferedImage imagenFondo;

    // Posición del fuego en el panel (para alinear con la chimenea)
    private int offsetX = 0;  // Desplazamiento horizontal (positivo = derecha, negativo = izquierda)
    private int offsetY = 0;  // Desplazamiento vertical (positivo = abajo, negativo = arriba)

    /**
     * Constructor de la vista
     * @param controlador Controlador del fuego
     * @param factorEscala Factor de escalado para visualización (1=original, 2=doble, etc)
     * @param anchoVentana Ancho fijo de la ventana
     * @param altoVentana Alto fijo de la ventana
     * @param posicionX Posición inicial X del fuego
     * @param posicionY Posición inicial Y del fuego
     */
    public FireView(FireController controlador, int factorEscala, int anchoVentana, int altoVentana, int posicionX, int posicionY) {
        this.controlador = controlador;
        this.factorEscala = factorEscala;

        FireModel modelo = controlador.getModelo();

        // Crear BufferedImage con acceso directo al buffer (ARGB para transparencia)
        this.imagenFuego = new BufferedImage(
            modelo.getAnchura(),
            modelo.getAltura(),
            BufferedImage.TYPE_INT_ARGB
        );

        // Obtener acceso directo al array de pixels
        this.datosImagen = ((DataBufferInt) imagenFuego.getRaster().getDataBuffer()).getData();

        // Intentar cargar imagen de fondo
        cargarImagenFondo();

        // Calcular posición del fuego (centrado + offset)
        int anchoFuegoEscalado = modelo.getAnchura() * factorEscala;
        int altoFuegoEscalado = modelo.getAltura() * factorEscala;

        // Calcular posición centrada
        int centroX = (anchoVentana - anchoFuegoEscalado) / 2;
        int centroY = (altoVentana - altoFuegoEscalado) / 2;

        // Aplicar offset desde el centro
        // Positivo = derecha/abajo, Negativo = izquierda/arriba
        this.offsetX = centroX + posicionX;
        this.offsetY = centroY + posicionY;

        // Configurar dimensiones del panel (tamaño fijo de ventana)
        setPreferredSize(new Dimension(anchoVentana, altoVentana));
        setOpaque(imagenFondo == null); // Transparente si no hay fondo
        if (imagenFondo == null) {
            setBackground(new Color(0, 0, 0, 0)); // Fondo transparente
        }
        setDoubleBuffered(true);
    }

    /**
     * Intenta cargar la imagen de fondo desde resources/images/
     */
    private void cargarImagenFondo() {
        String[] nombresArchivo = {"chimenea.png", "chimenea.jpg", "fondo.png", "fondo.jpg"};

        for (String nombre : nombresArchivo) {
            try {
                File archivo = new File("resources/images/" + nombre);
                if (archivo.exists()) {
                    imagenFondo = ImageIO.read(archivo);
                    System.out.println("✓ Imagen de fondo cargada: " + nombre);
                    System.out.println("  Dimensiones: " + imagenFondo.getWidth() + "x" + imagenFondo.getHeight());
                    return;
                }
            } catch (IOException e) {
                System.err.println("⚠ Error al cargar imagen: " + nombre);
            }
        }

        System.out.println("ℹ No se encontró imagen de fondo. Usando fondo negro.");
    }

    /**
     * Establece la posición del fuego en el panel (para alinear con la chimenea)
     * @param x Desplazamiento horizontal en píxeles
     * @param y Desplazamiento vertical en píxeles
     */
    public void setPosicionFuego(int x, int y) {
        this.offsetX = x;
        this.offsetY = y;
        repaint();
    }

    /**
     * Obtiene la posición X del fuego
     */
    public int getOffsetX() {
        return offsetX;
    }

    /**
     * Obtiene la posición Y del fuego
     */
    public int getOffsetY() {
        return offsetY;
    }

    /**
     * Actualiza el buffer de imagen con los colores actuales del modelo
     */
    public void renderizar() {
        FireModel modelo = controlador.getModelo();

        // Copiar colores del modelo directamente al buffer de imagen
        for (int i = 0; i < datosImagen.length; i++) {
            datosImagen[i] = modelo.getColorPorIndice(i);
        }

        // Solicitar repintado
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g;

        // Activar antialiasing para mejor calidad
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        // Dibujar imagen de fondo escalada al tamaño del panel si existe
        if (imagenFondo != null) {
            g2d.drawImage(imagenFondo, 0, 0, getWidth(), getHeight(), null);
        }

        // Dibujar fuego con posicionamiento y escalado
        if (imagenFuego != null) {
            g2d.drawImage(
                imagenFuego,
                offsetX, offsetY,
                imagenFuego.getWidth() * factorEscala,
                imagenFuego.getHeight() * factorEscala,
                null
            );
        }
    }
}

