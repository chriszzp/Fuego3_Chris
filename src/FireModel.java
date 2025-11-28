import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Random;

/**
 * Modelo del simulador de fuego.
 * Gestiona los buffers de temperatura, paleta de colores y algoritmos de propagación.
 */
public class FireModel {
    // Dimensiones del efecto
    private final int anchuraFuego;
    private final int alturaFuego;
    private final int alturaTotal; // Incluye líneas invisibles para ignición

    // Buffers de temperatura (unidimensionales para rendimiento)
    private final int[] bufferTemperatura;

    // Mapa de enfriamiento (ruido suavizado para efecto dinámico)
    private final int[] mapaEnfriamiento;

    // Paleta de colores (112 colores: temperatura -> RGB)
    private final int[] paletaColores;
    private final ArrayList<ColorMapping> puntosColor;

    // Parámetros ajustables del fuego
    private double frecuenciaChispas = 0.30; // 30% de probabilidad de chispa
    private double intensidadCalor = 1.5;
    private double tasaEnfriamiento = 2.5; // Aumentado para evitar estancamiento
    private int velocidadConveccion = 1; // Líneas por frame

    // Nuevos parámetros para contención
    private final int anchoAmortiguacion = 2; // Columnas de amortiguación a los lados
    private final boolean contencionActiva = true; // Activar/Desactivar contención

    // Constantes
    private static final int TEMPERATURA_MAXIMA = 1023;
    private static final int TAMANO_PALETA = 112;
    private static final int LINEAS_IGNICION = 2; // Líneas invisibles en la base

    private final Random random;
    private int offsetEnfriamiento = 0; // Para scroll del mapa de enfriamiento

    public FireModel(int anchura, int altura) {
        this.anchuraFuego = anchura;
        this.alturaFuego = altura;
        this.alturaTotal = altura + LINEAS_IGNICION;

        int tamanioBuffer = anchura * alturaTotal;
        this.bufferTemperatura = new int[tamanioBuffer];
        this.mapaEnfriamiento = new int[tamanioBuffer];
        this.paletaColores = new int[TAMANO_PALETA];
        this.puntosColor = new ArrayList<>();
        this.random = new Random();

        inicializarBuffers();
        generarMapaEnfriamiento();
        crearPaletaColores();
    }

    /**
     * Inicializa todos los buffers a 0
     */
    private void inicializarBuffers() {
        Arrays.fill(bufferTemperatura, 0);
    }

    /**
     * Genera el mapa de enfriamiento con ruido suavizado
     * Este mapa se usa para dar variación dinámica al enfriamiento
     */
    private void generarMapaEnfriamiento() {
        // Paso 1: Relleno aleatorio con mayor variación
        for (int i = 0; i < mapaEnfriamiento.length; i++) {
            mapaEnfriamiento[i] = random.nextInt(16); // Valores 0-15 para mayor contraste
        }

        // Paso 2: Suavizado (20 iteraciones para homogeneidad)
        for (int iteracion = 0; iteracion < 20; iteracion++) {
            suavizarMapaEnfriamiento();
        }
    }

    /**
     * Aplica suavizado al mapa de enfriamiento (promedio de vecinos)
     */
    private void suavizarMapaEnfriamiento() {
        int[] bufferTemp = new int[mapaEnfriamiento.length];

        for (int y = 1; y < alturaTotal - 1; y++) {
            for (int x = 1; x < anchuraFuego - 1; x++) {
                int pos = x + y * anchuraFuego;

                int suma = mapaEnfriamiento[pos]
                    + mapaEnfriamiento[pos - 1]
                    + mapaEnfriamiento[pos + 1]
                    + mapaEnfriamiento[pos - anchuraFuego]
                    + mapaEnfriamiento[pos + anchuraFuego];

                bufferTemp[pos] = suma / 5;
            }
        }

        // Copiar buffer temporal al mapa
        System.arraycopy(bufferTemp, 0, mapaEnfriamiento, 0, mapaEnfriamiento.length);
    }

    /**
     * Crea la paleta de colores del fuego (112 colores) con soporte de transparencia
     * Rangos:
     *   0-15: Transparente → Rojo (con alpha creciente)
     *   16-47: Rojo → Amarillo (naranjas, opacos)
     *   48-79: Amarillo → Blanco (opacos)
     *   80-111: Blancos intensos (totalmente opacos)
     */
    private void crearPaletaColores() {
        // Definir puntos clave de color con transparencia (ARGB)
        puntosColor.add(new ColorMapping(0, 0, 0, 0, 0));           // Negro transparente (alpha=0)
        puntosColor.add(new ColorMapping(15, 128, 0, 0, 180));      // Rojo oscuro semi-transparente
        puntosColor.add(new ColorMapping(16, 180, 0, 0, 255));      // Rojo opaco
        puntosColor.add(new ColorMapping(31, 220, 60, 0, 255));     // Rojo-naranja
        puntosColor.add(new ColorMapping(47, 255, 140, 0, 255));    // Naranja
        puntosColor.add(new ColorMapping(48, 255, 180, 0, 255));    // Naranja-amarillo
        puntosColor.add(new ColorMapping(63, 255, 220, 0, 255));    // Amarillo
        puntosColor.add(new ColorMapping(79, 255, 255, 100, 255));  // Amarillo claro
        puntosColor.add(new ColorMapping(80, 255, 255, 180, 255));  // Amarillo-blanco
        puntosColor.add(new ColorMapping(95, 255, 255, 220, 255));  // Casi blanco
        puntosColor.add(new ColorMapping(111, 255, 255, 255, 255)); // Blanco puro

        Collections.sort(puntosColor);

        // Interpolar colores entre puntos clave
        for (int i = 0; i < TAMANO_PALETA; i++) {
            paletaColores[i] = interpolarColor(i);
        }
    }

    /**
     * Interpola un color basado en el índice de temperatura (incluyendo alpha)
     */
    private int interpolarColor(int indice) {
        // Buscar los dos puntos entre los que interpolar
        ColorMapping anterior = puntosColor.get(0);
        ColorMapping siguiente = puntosColor.get(puntosColor.size() - 1);

        for (int i = 0; i < puntosColor.size() - 1; i++) {
            if (indice >= puntosColor.get(i).getTemperatura()
                && indice <= puntosColor.get(i + 1).getTemperatura()) {
                anterior = puntosColor.get(i);
                siguiente = puntosColor.get(i + 1);
                break;
            }
        }

        // Calcular factor de interpolación
        int rangoTemp = siguiente.getTemperatura() - anterior.getTemperatura();
        if (rangoTemp == 0) return anterior.getRGB();

        double factor = (double)(indice - anterior.getTemperatura()) / rangoTemp;

        // Interpolar cada componente ARGB (incluyendo alpha para transparencia)
        Color c1 = anterior.getColor();
        Color c2 = siguiente.getColor();

        int a = (int)(c1.getAlpha() + (c2.getAlpha() - c1.getAlpha()) * factor);
        int r = (int)(c1.getRed() + (c2.getRed() - c1.getRed()) * factor);
        int g = (int)(c1.getGreen() + (c2.getGreen() - c1.getGreen()) * factor);
        int b = (int)(c1.getBlue() + (c2.getBlue() - c1.getBlue()) * factor);

        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /**
     * ETAPA 1: IGNICIÓN (MEJORADA CON CONTENCIÓN Y VARIACIÓN)
     * Genera puntos de calor aleatorios solo en el área central,
     * respetando las zonas de amortiguación lateral.
     * Las chispas se generan con intensidades variadas usando distribución no uniforme
     * para evitar saturación y mantener detalles visuales.
     */
    public void generarIgnicion() {
        // Calcular área segura para ignición (excluyendo zonas de amortiguación)
        int xInicio = anchoAmortiguacion;
        int xFin = anchuraFuego - anchoAmortiguacion;

        // Generar chispas en las líneas de ignición (parte inferior invisible)
        for (int lineaIgnicion = 0; lineaIgnicion < LINEAS_IGNICION; lineaIgnicion++) {
            int y = alturaTotal - 1 - lineaIgnicion;
            int filaInicio = y * anchuraFuego;

            for (int x = 0; x < anchuraFuego; x++) {
                // Solo generar chispas en área central, fuera de zonas de amortiguación
                if (x >= xInicio && x < xFin && random.nextDouble() < frecuenciaChispas) {
                    // Generar chispa con distribución variada para evitar homogeneización
                    // Usamos múltiples estrategias para crear variación:
                    double tipoChispa = random.nextDouble();
                    int intensidad;

                    if (tipoChispa < 0.15) {
                        // 15% chispas débiles (200-500) - para detalles oscuros
                        intensidad = 200 + random.nextInt(300);
                    } else if (tipoChispa < 0.40) {
                        // 25% chispas medias (500-800) - para transiciones
                        intensidad = 500 + random.nextInt(300);
                    } else if (tipoChispa < 0.75) {
                        // 35% chispas fuertes (800-1023) - para llama principal
                        intensidad = 800 + random.nextInt(224);
                    } else {
                        // 25% chispas muy variadas (0-1023) - para variación natural
                        intensidad = random.nextInt(TEMPERATURA_MAXIMA + 1);
                    }

                    bufferTemperatura[filaInicio + x] = intensidad;
                } else {
                    // Sin chispa (especialmente en bordes)
                    bufferTemperatura[filaInicio + x] = 0;
                }
            }
        }
    }

    /**
     * ETAPA 2: PROPAGACIÓN DE CALOR (MEJORADA CON CONTENCIÓN Y ANTI-SATURACIÓN)
     * Calcula la propagación térmica usando vecindad ponderada
     * Respeta las zonas de amortiguación para contener el fuego
     * Incluye enfriamiento progresivo para evitar homogeneización en altas intensidades
     * Coeficientes según especificación:
     *   - Vecinos laterales: ×1.2
     *   - Posición actual: variable según intensidadCalor
     *   - Vecinos inferiores: ×0.7
     *   - Atenuación: ÷5.98569 + enfriamiento dinámico
     */
    public void propagarCalor() {
        // Calcular límites de procesamiento respetando zona de amortiguación
        int colInicio = anchoAmortiguacion;
        int colFin = this.anchuraFuego - anchoAmortiguacion;

        // Procesar desde la segunda fila hasta antes de las líneas de ignición
        for (int actualRow = this.alturaFuego - 2; (actualRow > 4); actualRow--) {
            int iniRow = this.anchuraFuego * actualRow;
            int iniBelowRow = iniRow + this.anchuraFuego;

            // Procesar solo dentro de la zona segura (excluyendo amortiguación)
            for (int actualCol = colInicio; (actualCol < colFin); actualCol++) {
                int pos = iniRow + actualCol;
                int posBelow = iniBelowRow + actualCol;

                // Calcular temperatura promedio ponderada
                double tempCalculada = (bufferTemperatura[pos - 1] * 1.2D
                    + bufferTemperatura[pos] * intensidadCalor
                    + bufferTemperatura[pos + 1] * 1.2D
                    + bufferTemperatura[posBelow - 1] * 0.7D
                    + bufferTemperatura[posBelow] * 0.7D
                    + bufferTemperatura[posBelow + 1] * 0.7D) / 5.98569;

                // Aplicar enfriamiento base
                tempCalculada -= tasaEnfriamiento;

                // ANTI-SATURACIÓN: Enfriamiento progresivo adicional para temperaturas altas
                // Esto evita que todo se vuelva blanco/homogéneo cuando la intensidad es alta
                if (tempCalculada > 800) {
                    // Para temperaturas muy altas, aplicar enfriamiento extra proporcional
                    double factorExtra = (tempCalculada - 800) / 223.0; // 0.0 a 1.0
                    tempCalculada -= factorExtra * 3.5; // Hasta 3.5 puntos extra de enfriamiento
                } else if (tempCalculada > 600) {
                    // Para temperaturas medias-altas, enfriamiento moderado extra
                    double factorExtra = (tempCalculada - 600) / 200.0;
                    tempCalculada -= factorExtra * 1.5;
                }

                // Aplicar límites
                int nuevaTemp = (int) tempCalculada;
                if (nuevaTemp < 0) {
                    bufferTemperatura[pos] = 0;
                } else if (nuevaTemp > TEMPERATURA_MAXIMA) {
                    bufferTemperatura[pos] = TEMPERATURA_MAXIMA;
                } else {
                    bufferTemperatura[pos] = nuevaTemp;
                }
            }
        }
    }

    /**
     * ETAPA 3: ENFRIAMIENTO
     * Aplica el mapa de enfriamiento con scroll para dinamismo
     */
    public void aplicarEnfriamiento() {
        for (int y = 0; y < alturaTotal; y++) {
            int filaActual = y * anchuraFuego;

            // Calcular posición en el mapa con scroll circular
            int yMapa = (y + offsetEnfriamiento) % alturaTotal;
            int filaMapa = yMapa * anchuraFuego;

            for (int x = 0; x < anchuraFuego; x++) {
                int pos = filaActual + x;
                int posMapa = filaMapa + x;

                // Restar valor de enfriamiento
                int nuevaTemp = bufferTemperatura[pos] - mapaEnfriamiento[posMapa];
                bufferTemperatura[pos] = Math.max(0, nuevaTemp);
            }
        }

        // Incrementar offset para scroll ascendente
        offsetEnfriamiento = (offsetEnfriamiento + velocidadConveccion) % alturaTotal;
    }

    /**
     * ETAPA 4: CONVECCIÓN
     * Scroll ascendente del buffer de temperatura
     */
    public void aplicarConveccion() {
        // Hacer scroll ascendente (mover todo hacia arriba)
        int bytesAMover = anchuraFuego * (alturaTotal - velocidadConveccion);
        System.arraycopy(bufferTemperatura, anchuraFuego * velocidadConveccion,
                        bufferTemperatura, 0, bytesAMover);

        // Las líneas inferiores se llenarán en la siguiente ignición
    }

    /**
     * CORRECCIÓN: APLICAR PAREDES TÉRMICAS
     * Mantiene las zonas de amortiguación permanentemente frías (temperatura 0)
     * Crea un efecto de "contenedor" que impide que el fuego se escape por los bordes
     */
    public void aplicarParedesTermicas() {
        if (!contencionActiva) return;

        // Enfriar bordes laterales izquierdo y derecho
        for (int y = 0; y < alturaTotal; y++) {
            int filaActual = y * anchuraFuego;

            // Zona de amortiguación izquierda
            for (int x = 0; x < anchoAmortiguacion; x++) {
                bufferTemperatura[filaActual + x] = 0;
            }

            // Zona de amortiguación derecha
            for (int x = anchuraFuego - anchoAmortiguacion; x < anchuraFuego; x++) {
                bufferTemperatura[filaActual + x] = 0;
            }
        }
    }


    /**
     * Obtiene el color por índice directo del buffer visible
     */
    public int getColorPorIndice(int indice) {
        if (indice < 0 || indice >= anchuraFuego * alturaFuego) {
            return paletaColores[0];
        }

        int temperatura = bufferTemperatura[indice];
        int indiceColor = (temperatura * (TAMANO_PALETA - 1)) / TEMPERATURA_MAXIMA;
        indiceColor = Math.max(0, Math.min(TAMANO_PALETA - 1, indiceColor));

        return paletaColores[indiceColor];
    }

    // Getters y setters para parámetros ajustables

    public int getAnchura() {
        return anchuraFuego;
    }

    public int getAltura() {
        return alturaFuego;
    }

    public double getFrecuenciaChispas() {
        return frecuenciaChispas;
    }

    public void setFrecuenciaChispas(double frecuenciaChispas) {
        this.frecuenciaChispas = Math.max(0.0, Math.min(1.0, frecuenciaChispas));
    }

    public void setIntensidadCalor(double intensidadCalor) {
        this.intensidadCalor = Math.max(0.5, Math.min(3.0, intensidadCalor));
    }


    public void setTasaEnfriamiento(double tasaEnfriamiento) {
        this.tasaEnfriamiento = Math.max(0.0, Math.min(5.0, tasaEnfriamiento));
    }


    public void setVelocidadConveccion(int velocidadConveccion) {
        this.velocidadConveccion = Math.max(1, Math.min(3, velocidadConveccion));
    }
}

