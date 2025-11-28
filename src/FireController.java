/**
 * Controlador del simulador de fuego.
 * Coordina el ciclo de animación y la actualización del modelo.
 */
public class FireController implements Runnable {
    private final FireModel modelo;
    private FireView vista;
    private Thread hiloAnimacion;
    private boolean ejecutando;
    private boolean pausado;

    // Control de FPS
    private static final int FPS_OBJETIVO = 60;
    private static final long TIEMPO_FRAME = 1000 / FPS_OBJETIVO; // milisegundos

    private double fpsActual;
    private long contadorFrames;

    /**
     * Constructor del controlador
     * @param anchura Anchura del efecto en pixels
     * @param altura Altura del efecto en pixels
     */
    public FireController(int anchura, int altura) {
        this.modelo = new FireModel(anchura, altura);
        this.ejecutando = false;
        this.pausado = false;
        this.fpsActual = 0.0;
        this.contadorFrames = 0;
    }

    /**
     * Asocia una vista al controlador
     */
    public void setVista(FireView vista) {
        this.vista = vista;
    }

    /**
     * Inicia el ciclo de animación
     */
    public void iniciar() {
        if (!ejecutando) {
            ejecutando = true;
            pausado = false;
            hiloAnimacion = new Thread(this, "FireAnimationThread");
            hiloAnimacion.start();
        }
    }

    /**
     * Detiene el ciclo de animación
     */
    public void detener() {
        ejecutando = false;
        if (hiloAnimacion != null) {
            try {
                hiloAnimacion.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Pausa/reanuda la animación
     */
    public void togglePausa() {
        pausado = !pausado;
    }

    /**
     * Ciclo principal de animación
     */
    @Override
    public void run() {
        long ultimoTiempo = System.nanoTime();
        long tiempoAcumulado = 0;
        int framesProcesados = 0;

        while (ejecutando) {
            long tiempoActual = System.nanoTime();
            long deltaTiempo = tiempoActual - ultimoTiempo;
            ultimoTiempo = tiempoActual;

            tiempoAcumulado += deltaTiempo;
            framesProcesados++;

            // Calcular FPS cada segundo
            if (tiempoAcumulado >= 1_000_000_000L) {
                fpsActual = framesProcesados / (tiempoAcumulado / 1_000_000_000.0);
                framesProcesados = 0;
                tiempoAcumulado = 0;
            }

            if (!pausado) {
                // Ejecutar ciclo de actualización
                actualizarModelo();

                // Renderizar si hay vista asociada
                if (vista != null) {
                    vista.renderizar();
                }
            }

            // Control de framerate
            try {
                Thread.sleep(TIEMPO_FRAME);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    /**
     * Actualiza el modelo ejecutando las 4 etapas del algoritmo + contención de bordes
     */
    private void actualizarModelo() {
        // ETAPA 1: Ignición (generación de chispas)
        modelo.generarIgnicion();

        // ETAPA 2: Propagación de calor
        modelo.propagarCalor();

        // ETAPA 3: Enfriamiento
        modelo.aplicarEnfriamiento();

        // ETAPA 4: Convección (scroll ascendente)
        modelo.aplicarConveccion();

        // CORRECCIÓN: Aplicar paredes térmicas (contención de bordes)
        modelo.aplicarParedesTermicas();

        contadorFrames++;
    }

    /**
     * Ejecuta un único frame de actualización (útil en modo pausa)
     */
    public void avanzarUnFrame() {
        actualizarModelo();
        if (vista != null) {
            vista.renderizar();
        }
    }

    // Getters

    public FireModel getModelo() {
        return modelo;
    }


    public boolean isPausado() {
        return pausado;
    }

    public double getFpsActual() {
        return fpsActual;
    }

    public long getContadorFrames() {
        return contadorFrames;
    }
}

