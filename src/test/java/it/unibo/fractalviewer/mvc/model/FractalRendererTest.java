package it.unibo.fractalviewer.mvc.model;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Test della classe FractalRenderer.
 *
 * <p>
 * Verifica la generazione dell'immagine, la conversione
 * delle coordinate, la colorazione dei pixel e la gestione
 * dei parametri non validi.
 */

class FractalRendererTest {

    private static final int TEST_MAX_ITERATIONS = 5;
    private static final int IMAGE_WIDTH = 200;
    private static final int IMAGE_HEIGHT = 100;
    private static final int EXPECTED_PIXEL_COUNT = 20_000;
    private static final double DEFAULT_SCALE = 0.005;
    private static final double DELTA = 1e-12;

    private static final int TEST_WIDTH = 800;
    private static final int TEST_HEIGHT = 600;
    private static final int INVALID_DIMENSION = 5000;

    private static final int SMALL_SIZE = 2;
    private static final int SINGLE_ROW_HEIGHT = 1;
    private static final int DEFAULT_ITERATIONS = 100;
    private static final int EXPECTED_CALLS = 4;
    private static final int TEST_ITERATION_RESULT = 50;

    private static final int BLACK = 0xFF000000;
    private static final int DARK_GRAY = 0xFF020202;
    private static final int GRAY = 0xFF7F7F7F;
    private static final int RED = 0xFFFF0000;

    // Utilizziamo un calculator fittizio in modo da verificare esclusivamente
    // il comportamento di FractalRenderer, escludendo così possibili casi speciali
    // legati a Mandelbrot, Julia etc (vedi: "test double", "test stub").
    private final FractalCalculator calculator = (real, imaginary, maxIterations) -> TEST_MAX_ITERATIONS;
    private final FractalRenderer renderer = new FractalRenderer();
    private final ColorPalette palette = new GrayscalePalette();

    /**
     * Verifica che il renderer generi il numero corretto di pixel.
     */
    @Test
    void testImageDimensions() {
        final int[] pixels = renderer.render(
                IMAGE_WIDTH, IMAGE_HEIGHT, -0.5, 0.0,
                DEFAULT_SCALE, DEFAULT_ITERATIONS, calculator, palette);

        assertEquals(EXPECTED_PIXEL_COUNT, pixels.length);
    }

    /**
     * Verifica che risoluzioni non valide vengano rifiutate.
     */
    @Test
    void testInvalidResolution() {
        assertThrows(IllegalArgumentException.class,
                () -> renderer.render(
                        0, TEST_HEIGHT, 0, 0,
                        DEFAULT_SCALE, DEFAULT_ITERATIONS, calculator, palette));

        assertThrows(IllegalArgumentException.class,
                () -> renderer.render(
                        TEST_WIDTH, -TEST_HEIGHT, 0, 0,
                        DEFAULT_SCALE, DEFAULT_ITERATIONS, calculator, palette));

        assertThrows(IllegalArgumentException.class,
                () -> renderer.render(
                        INVALID_DIMENSION, INVALID_DIMENSION, 0, 0,
                        DEFAULT_SCALE, DEFAULT_ITERATIONS, calculator, palette));
    }

    /**
     * Verifica che parametri di rendering non validi
     * generino un'eccezione.
     */
    @Test
    void testInvalidParameters() {
        assertThrows(IllegalArgumentException.class,
                                 () -> renderer.render(
                                    10, 10, 0, 0,
                                    0, DEFAULT_ITERATIONS, calculator, palette));

        assertThrows(IllegalArgumentException.class,
                                 () -> renderer.render(
                                    10, 10, 0, 0, -1,
                                    DEFAULT_ITERATIONS, calculator, palette));

        assertThrows(IllegalArgumentException.class,
                                 () -> renderer.render(
                                    10, 10, 0, 0,
                                    1, 0, calculator, palette));

        assertThrows(IllegalArgumentException.class,
                                 () -> renderer.render(
                                    10, 10, Double.NaN, 0,
                                    1, DEFAULT_ITERATIONS, calculator, palette));

        assertThrows(IllegalArgumentException.class,
                                 () -> renderer.render(
                                    10, 10, 0, Double.POSITIVE_INFINITY,
                                    1, DEFAULT_ITERATIONS, calculator, palette));
    }

    /**
     * Verifica la conversione delle coordinate dei pixel
     * in punti del piano complesso.
     */
    @Test
    void testCoordinateMapping() {
        // Consideriamo un'immagine 2x2 con centro (0, 0) e scala 1.
        // Le componenti di ciascun pixel vengono così calcolate:
        // real = centerX + (x - (width / 2)) * scale
        // imaginary = centerY - (y - (height / 2)) * scale

        final double[][] expected = {
                {-1.0, 1.0},
                {0.0, 1.0},
                {-1.0, 0.0},
                {0.0, 0.0},
        };

        final int[] index = {0};

        final FractalCalculator testCalculator =
                (real, imaginary, maxIterations) -> {
                    final int position = index[0];
                    index[0]++;

                    assertTrue(position < expected.length);
                    assertEquals(expected[position][0], real, DELTA);
                    assertEquals(expected[position][1], imaginary, DELTA);

                    return TEST_MAX_ITERATIONS;
                };

        renderer.render(
                SMALL_SIZE, SMALL_SIZE, 0, 0, 1,
                DEFAULT_ITERATIONS, testCalculator, palette);

        assertEquals(expected.length, index[0]);
    }

    /**
     * Verifica che i pixel siano memorizzati
     * nell'ordine corretto all'interno dell'array.
     */
    @Test
    void testPixelOrder() {
        // La funzione lambda permette di generare due pixel con colori differenti.
        final FractalCalculator testCalculator =
                (real, imaginary, maxIterations) -> (int) (real + 1);

        final int[] pixels = renderer.render(
                SMALL_SIZE, SINGLE_ROW_HEIGHT, 0, 0, 1,
                DEFAULT_ITERATIONS, testCalculator, palette);

        // Secondo la formula per calcolare la tonalità di grigio:
        // 255 * 0 / 100 == 0
        // 255 * 1 / 100 == 2
        assertArrayEquals(
                new int[] {
                        BLACK,
                        DARK_GRAY,
                },
                pixels
        );
    }

    /**
     * Verifica che il renderer utilizzi correttamente
     * il calcolatore fornito.
     */
    @Test
    void testCalculatorUsage() {
        final int[] calls = {0};

        final FractalCalculator testCalculator =
                (real, imaginary, maxIterations) -> {
                    calls[0]++;
                    assertEquals(DEFAULT_ITERATIONS, maxIterations);
                    return TEST_ITERATION_RESULT;
                };

        final int[] pixels = renderer.render(
                SMALL_SIZE, SMALL_SIZE, 0, 0, 1,
                DEFAULT_ITERATIONS, testCalculator, palette);

        assertEquals(EXPECTED_CALLS, calls[0]);

        // 255 * 50 / 100 == 127 (7F)
        for (final int pixel : pixels) {
            assertEquals(GRAY, pixel);
        }
    }

    /**
     * Verifica che il renderer utilizzi la palette ricevuta
     * per determinare il colore dei pixel.
     */
    @Test
    void testColorPalette() {
        // Istanziamo una palette fittizia che restituisce sempre lo stesso colore.
        final ColorPalette testPalette = new ColorPalette() {
            @Override
            public int colorFor(final int iterations, final int maxIterations) {
                return RED;
            }

            @Override
            public String getName() {
                return "Palette";
            }
        };

        final int[] pixels = renderer.render(
                SMALL_SIZE, SMALL_SIZE, 0.0, 0.0, 1.0,
                DEFAULT_ITERATIONS, calculator, testPalette);

        for (final int pixel : pixels) {
            assertEquals(RED, pixel);
        }
    }

    /**
     * Verifica che il renderer rifiuti una palette nulla.
     */
    @Test
    void testNullPalette() {
        assertThrows(
                NullPointerException.class,
                () -> renderer.render(
                        SMALL_SIZE, SMALL_SIZE, 0.0, 0.0, 1.0,
                        DEFAULT_ITERATIONS, calculator, null)
        );
    }
}
