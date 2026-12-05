package it.unibo.fractalviewer.mvc.model;

import java.util.Objects;

/**
 * Genera un'immagine di un frattale a partire da un algoritmo
 * che implementa l'interfaccia FractalCalculator.
 *
 * <p>Spiegazione del funzionamento:
 * Il renderer converte le coordinate dei pixel in punti del 
 * piano complesso e assegna un color a ciascun pixel in base 
 * al numero di iterazioni calcolate.
 */
public final class FractalRenderer {

  private static final long MAX_PIXELS = 10_000_000L;

  /**
   * Genera un'immagine del frattale, in formato ARGB. 
   *
   * @param width La larghezza dell'immagine.
   * @param height L'altezza dell'immagine.
   * @param centerX La parte reale del centro.
   * @param centerY La parte immaginaria del centro.
   * @param scale L'unità del piano complesso per pixel.
   * @param maxIterations Il numero massimo di iterazioni consentite.
   * @param calculator Il calculator del frattale da utilizzare.
   * @param palette La palette di colori da utilizzare.
   * @return L'array contenente i colori ARGB dei pixel.
   * @throws NullPointerException Se la palette è NULL.
   * @throws IllegalArgumentException Se i parametri non sono validi.
   */
  public int[] render(final int width, 
                      final int height, 
                      final double centerX, 
                      final double centerY, 
                      final double scale, 
                      final int maxIterations,
                      final FractalCalculator calculator,
                      final ColorPalette palette) {

    if (width <= 0 || height <= 0 || (long) width * height > MAX_PIXELS || !Double.isFinite(centerX)
        || !Double.isFinite(centerY) || !Double.isFinite(scale) || scale <= 0 || maxIterations <= 0) {
          throw new IllegalArgumentException("Parametri di rendering non validi.");
    }

    Objects.requireNonNull(palette, "La palette non può essere NULL.");
    Objects.requireNonNull(calculator, "Il Calculator non può essere NULL.");
 
    final int[] pixels = new int[width * height];

    for (int y = 0; y < height; y++) {
      for (int x = 0; x < width; x++) {
        final double real = centerX + (x - width / 2.0) * scale;
        final double imaginary = centerY - (y - height / 2.0) * scale;

        final int iterations = calculator.calculate(real, imaginary, maxIterations);

        pixels[y * width + x] = palette.colorFor(iterations, maxIterations);
      }
    }

    return pixels;
  }
}
