package it.unibo.fractalviewer.mvc.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Test della classe GrayscalePalette.
 *
 * <p>
 * Verifica la conversione del numero di iterazioni
 * in colori ARGB.
 */
class GrayscalePaletteTest {

    /** Numero massimo di iterazioni utilizzato nei test. */
    private static final int MAX_ITERATIONS = 100;

    /** Numero di iterazioni oltre il limite massimo. */
    private static final int ABOVE_MAX_ITERATIONS = 150;

    /** Numero di iterazioni utilizzato per il colore intermedio. */
    private static final int MIDDLE_ITERATIONS = 50;

    /** Numero di iterazioni vicino al limite massimo. */
    private static final int NEAR_MAX_ITERATIONS = 99;

    /** Colore nero in formato ARGB. */
    private static final int BLACK = 0xFF000000;

    /** Colore grigio intermedio in formato ARGB. */
    private static final int MIDDLE_GRAY = 0xFF7F7F7F;

    /** Colore grigio chiaro in formato ARGB. */
    private static final int LIGHT_GRAY = 0xFFFCFCFC;

    /** Palette utilizzata nei test. */
    private final ColorPalette palette = new GrayscalePalette();

    /**
     * Verifica che i punti che raggiungono o superano il
     * limite massimo di iterazioni siano neri.
     */
    @Test
    void testInternalPointColor() {
        assertEquals(
                BLACK,
                palette.colorFor(MAX_ITERATIONS, MAX_ITERATIONS)
        );

        assertEquals(
                BLACK,
                palette.colorFor(
                        ABOVE_MAX_ITERATIONS,
                        MAX_ITERATIONS
                )
        );
    }

    /**
     * Verifica la corretta conversione delle iterazioni
     * in un colore ARGB in scala di grigi.
     */
    @Test
    void testColor() {
        // 255 * 50 / 100 equivale a circa 127 (7F in esadecimale).
        assertEquals(
                MIDDLE_GRAY,
                palette.colorFor(MIDDLE_ITERATIONS, MAX_ITERATIONS)
        );
    }

    /**
     * Verifica la colorazione dei punti con un numero di
     * iterazioni vicino agli estremi dell'intervallo.
     */
    @Test
    void testBoundaryIterations() {
        assertEquals(
                BLACK,
                palette.colorFor(0, MAX_ITERATIONS)
        );

        // 255 * 99 / 100 equivale a circa 252 (FC in esadecimale).
        assertEquals(
                LIGHT_GRAY,
                palette.colorFor(NEAR_MAX_ITERATIONS, MAX_ITERATIONS)
        );
    }
}
