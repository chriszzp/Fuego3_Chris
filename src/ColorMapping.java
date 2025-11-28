import java.awt.Color;

/**
 * DTO que mapea una temperatura específica a un color ARGB (con transparencia).
 * Utilizado para construir la paleta de colores del efecto de fuego.
 */
public class ColorMapping implements Comparable<ColorMapping> {
    private final int temperatura;
    private final Color color;

    public ColorMapping(int temperatura, Color color) {
        this.temperatura = temperatura;
        this.color = color;
    }

    public ColorMapping(int temperatura, int red, int green, int blue) {
        this.temperatura = temperatura;
        this.color = new Color(red, green, blue, 255); // Alpha = 255 (opaco) por defecto
    }

    public ColorMapping(int temperatura, int red, int green, int blue, int alpha) {
        this.temperatura = temperatura;
        this.color = new Color(red, green, blue, alpha);
    }

    public int getTemperatura() {
        return temperatura;
    }

    public Color getColor() {
        return color;
    }

    public int getRGB() {
        return color.getRGB();
    }

    @Override
    public int compareTo(ColorMapping otro) {
        return Integer.compare(this.temperatura, otro.temperatura);
    }

    @Override
    public String toString() {
        return String.format("Temp: %d -> ARGB(%d, %d, %d, %d)",
            temperatura, color.getAlpha(), color.getRed(), color.getGreen(), color.getBlue());
    }
}

