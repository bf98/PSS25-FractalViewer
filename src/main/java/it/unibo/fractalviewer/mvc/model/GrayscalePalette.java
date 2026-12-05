package it.unibo.fractalviewer.mvc.model;

/**
 * Implementa una palette in scala di grigi.
 */
public final class GrayscalePalette implements ColorPalette {

    /** Valore ARGB del colore nero. */
    private static final int BLACK = 0xFF000000;

    /** Valore massimo di intensità per un canale RGB. */
    private static final double MAX_COLOR_VALUE = 255.0;

    /**
     * Restituisce il colore ARGB associato al numero di iterazioni.
     *
     * @param iterations le iterazioni eseguite.
     * @param maxIterations il limite massimo di iterazioni.
     * @return il colore del punto in formato ARGB.
     */
    @Override
    public int colorFor(final int iterations, final int maxIterations) {
        if (iterations >= maxIterations) {
            return BLACK;
        }

        final int gray =
                (int) (MAX_COLOR_VALUE * iterations / maxIterations);

        return BLACK | (gray << 16) | (gray << 8) | gray;
    }

    /**
     * Restituisce il nome della palette.
     *
     * @return il nome della palette.
     */
    @Override
    public String getName() {
        return "Grayscale";
    }
}
