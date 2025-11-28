# Simulador de Fuego Dinámico - Demoscene Effect

## Descripción
Implementación completa de un simulador de fuego realista usando técnicas de demoscene clásicas. 
El efecto utiliza propagación térmica procedural con arquitectura MVC en Java.

## Características Principales

### Arquitectura MVC
- **FireModel**: Gestión de buffers de temperatura, paleta de colores y algoritmos
- **FireView**: Renderizado optimizado con BufferedImage y acceso directo a pixels
- **FireController**: Coordinación del ciclo de animación a 30 FPS
- **ColorMapping**: DTO para mapeo temperatura → color

### Algoritmo de Fuego (4 Etapas)

#### 1. IGNICIÓN
Genera puntos de calor aleatorios (0-1023) en líneas invisibles de la base.
- **Parámetro**: `frecuenciaChispas` (0.0-1.0, default: 0.30)
- Líneas de ignición: 2 (invisibles en renderizado)

#### 2. PROPAGACIÓN DE CALOR
Cálculo térmico usando vecindad ponderada:
```
Suma = pixel_actual × 1.5
     + pixel_izquierda × 1.2
     + pixel_derecha × 1.2
     + pixel_inferior_izq × 0.7
     + pixel_inferior_centro × 0.7
     + pixel_inferior_der × 0.7

temperatura_nueva = (Suma ÷ 5.98569) - 1.8
```
- **Parámetros ajustables**:
  - `intensidadCalor`: Multiplicador del pixel actual (default: 1.5)
  - `tasaEnfriamiento`: Valor restado tras división (default: 1.8)

#### 3. ENFRIAMIENTO
Aplica mapa de enfriamiento con ruido suavizado:
- Mapa generado con valores aleatorios 0-3
- Suavizado con 20 iteraciones de promediado de vecinos
- Scroll ascendente circular para dinamismo

#### 4. CONVECCIÓN
Scroll ascendente del buffer de temperatura:
- **Parámetro**: `velocidadConveccion` (1-3 líneas/frame, default: 1)

### Sistema de Paleta de Colores

Paleta de **112 colores** organizada en 4 rangos:

| Rango      | Colores | Transición           |
|------------|---------|----------------------|
| 0-15       | 16      | Negro → Rojo oscuro  |
| 16-47      | 32      | Rojo → Amarillo      |
| 48-79      | 32      | Amarillo → Blanco    |
| 80-111     | 32      | Blancos intensos     |

**Puntos clave de interpolación**:
- Temp 0: Negro (0, 0, 0)
- Temp 15: Rojo oscuro (128, 0, 0)
- Temp 31: Rojo-naranja (220, 60, 0)
- Temp 47: Naranja (255, 140, 0)
- Temp 63: Amarillo (255, 220, 0)
- Temp 79: Amarillo claro (255, 255, 100)
- Temp 95: Casi blanco (255, 255, 220)
- Temp 111: Blanco puro (255, 255, 255)

## Configuración del Efecto

### Dimensiones
```java
private static final int ANCHO_FUEGO = 320;   // Anchura del efecto
private static final int ALTO_FUEGO = 200;    // Altura del efecto
private static final int FACTOR_ESCALA = 3;   // Escalado de visualización
```

### Parámetros Ajustables en Tiempo Real

#### Mediante Sliders
1. **Frecuencia de Chispas** (0-100%)
   - Controla la probabilidad de generación de chispas
   - Mayor valor = más fuego intenso y continuo

2. **Intensidad de Calor** (0.5-3.0)
   - Multiplicador del pixel actual en propagación
   - Mayor valor = llamas más altas y brillantes

3. **Tasa de Enfriamiento** (0.0-5.0)
   - Cantidad de temperatura restada por frame
   - Mayor valor = fuego más bajo y rápido

4. **Velocidad de Convección** (1-3)
   - Líneas de scroll ascendente por frame
   - Mayor valor = llamas más rápidas

#### Mediante Código
```java
FireModel modelo = controlador.getModelo();
modelo.setFrecuenciaChispas(0.40);    // 40% chispas
modelo.setIntensidadCalor(2.0);       // Doble intensidad
modelo.setTasaEnfriamiento(1.5);      // Enfriamiento medio
modelo.setVelocidadConveccion(2);     // 2 líneas/frame
```

## Controles de Teclado

| Tecla   | Acción                                  |
|---------|-----------------------------------------|
| ESPACIO | Pausar/Reanudar animación               |
| ESC     | Salir del programa                      |
| →       | Avanzar un frame (solo en pausa)        |
| R       | Reiniciar simulador                     |

## Compilación y Ejecución

### Compilar
```bash
cd src
javac *.java
```

### Ejecutar
```bash
java Main
```

## Optimizaciones de Rendimiento

### Arrays Unidimensionales
Todos los buffers usan arrays unidimensionales para maximizar rendimiento:
```java
int pos = x + y * anchura;  // Conversión 2D → 1D
```

### Double Buffering
- Buffer principal: `bufferTemperatura`
- Buffer auxiliar: `bufferTemperaturaAux`
- Evita flickering y artefactos visuales

### Acceso Directo a Pixels
```java
DataBufferInt buffer = imagenFuego.getRaster().getDataBuffer();
int[] pixels = buffer.getData();
// Escritura directa sin overhead de setRGB()
```

### Tipado Consistente
- Temperaturas: `int` (0-1023)
- Colores: `int` formato ARGB (0xAARRGGBB)
- Evita conversiones y boxing/unboxing

## Arquitectura de Clases

```
Main.java
├── FireController.java
│   ├── FireModel.java
│   │   └── ColorMapping.java
│   └── FireView.java
```

### Responsabilidades

**Main**
- Inicialización de la aplicación
- Creación de GUI con controles
- Gestión de eventos de teclado

**FireController**
- Ciclo de animación (Thread independiente)
- Coordinación de las 4 etapas
- Control de FPS (30 objetivo)

**FireModel**
- Gestión de buffers de temperatura
- Implementación de algoritmos
- Generación y gestión de paleta de colores

**FireView**
- Renderizado con BufferedImage
- Escalado de visualización
- Información de estado (FPS, estadísticas)

**ColorMapping**
- DTO para puntos de color clave
- Comparable para ordenación
- Utilizado en interpolación de paleta

## Requisitos del Sistema

- **Java**: JDK 8 o superior
- **Memoria**: Mínimo 64 MB heap
- **CPU**: Cualquier procesador moderno
- **SO**: Windows, Linux, macOS (multiplataforma)

## Variaciones Posibles

### Máscaras de Ignición
En lugar de chispas aleatorias en toda la base, usar máscaras para:
- Texto ardiente
- Formas geométricas
- Logos animados
- Bolas de fuego

### Paletas Alternativas
Modificar `crearPaletaColores()` para:
- Fuego azul/frío
- Fuego verde (plasma)
- Efectos de lava
- Auroras boreales

### Efectos Adicionales
- Deformación (wave effects)
- Partículas de humo
- Reflejos y sombras
- Múltiples fuentes de fuego

## Créditos

Basado en técnicas clásicas de demoscene y el artículo original sobre efectos de fuego procedurales.
Implementación educativa para el curso de Servicios y Procesos (GSDAM 25-26).

## Licencia

Código educativo de uso libre.

