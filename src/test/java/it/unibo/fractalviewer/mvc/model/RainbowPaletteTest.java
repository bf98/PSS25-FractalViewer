package it.unibo.fractalviewer.mvc.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/**
 * Test della classe RainbowPalette.
 *
 * <p>
 * Verifica la conversione del numero di iterazioni
 * in colori ARGB.
 */
class RainbowPaletteTest {

    /** Numero massimo di iterazioni utilizzato nei test. */
    private static final int MAX_ITERATIONS = 100;

    /** Numero di iterazioni oltre il limite massimo. */
    private static final int ABOVE_MAX_ITERATIONS = 150;

    /** Numero di iterazioni per il colore intermedio. */
    private static final int MIDDLE_ITERATIONS = 50;

    /** Numero di iterazioni vicino al limite massimo. */
    private static final int NEAR_MAX_ITERATIONS = 99;

    /** Colore nero in formato ARGB. */
    private static final int BLACK = 0xFF000000;

    /** Colore ciano in formato ARGB. */
    private static final int CYAN = 0xFF33FFFF;

    /** Colore rosso in formato ARGB. */
    private static final int RED = 0xFFFF3333;

    /** Palette utilizzata nei test. */
    private final ColorPalette palette = new RainbowPalette();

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
     * in un colore ARGB.
     */
    @Test
    void testColor() {
        // 50 / 100 è 0.5: il colore atteso è ciano.
        assertEquals(
                CYAN,
                palette.colorFor(MIDDLE_ITERATIONS, MAX_ITERATIONS)
        );
    }

    /**
     * Verifica la colorazione dei punti con un numero di
     * iterazioni vicino agli estremi dell'intervallo.
     */
    @Test
    void testBoundaryIterations() {
        // Con zero iterazioni il colore atteso è rosso.
        assertEquals(
                RED,
                palette.colorFor(0, MAX_ITERATIONS)
        );

        assertNotEquals(
                BLACK,
                palette.colorFor(NEAR_MAX_ITERATIONS, MAX_ITERATIONS)
        );
    }
}
