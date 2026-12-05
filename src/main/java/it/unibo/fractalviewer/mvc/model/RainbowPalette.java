package it.unibo.fractalviewer.mvc.model;

import java.awt.Color;

/**
 * Implementa una palette arcobaleno per la colorazione dei frattali.
 */
public final class RainbowPalette implements ColorPalette {

    /** Colore nero ARGB per i punti che non raggiungono la fuga. */
    private static final int BLACK = 0xFF000000;

    /** Saturazione utilizzata nella conversione HSB in RGB. */
    private static final float SATURATION = 0.8f;

    /** Luminosità utilizzata nella conversione HSB in RGB. */
    private static final float BRIGHTNESS = 1.0f;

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

        final float hue = (float) iterations / maxIterations;

        return Color.HSBtoRGB(hue, SATURATION, BRIGHTNESS);
    }

    /**
     * Restituisce il nome della palette.
     *
     * @return il nome della palette.
     */
    @Override
    public String getName() {
        return "Rainbow";
    }
}
