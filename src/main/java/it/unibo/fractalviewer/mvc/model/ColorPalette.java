package it.unibo.fractalviewer.mvc.model;

/**
 * Definisce il comportamento comune delle palette di colore.
 */
public interface ColorPalette {

    /**
     * Restituisce il colore ARGB associato a un punto.
     *
     * @param iterations le iterazioni eseguite.
     * @param maxIterations il limite massimo di iterazioni.
     * @return il colore del punto in formato ARGB.
     */
    int colorFor(int iterations, int maxIterations);

    /**
     * Restituisce il nome della palette.
     *
     * @return il nome della palette.
     */
    String getName();
}
