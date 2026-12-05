package it.unibo.fractalviewer.mvc.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
/**
 * Test della classe FractalModel.
 * 
 * <p>
 * Verifica la gestione dei parametri della visualizzazione
 * e il rifiuto dei parametri non validi.
 */

class FractalModelTest {

    private static final int DEFAULT_WIDTH = 640;
    private static final int DEFAULT_HEIGHT = 480;
    private static final int TEST_WIDTH = 800;
    private static final int TEST_HEIGHT = 600;
    private static final int LARGE_WIDTH = 1280;
    private static final int LARGE_HEIGHT = 960;
    private static final int INVALID_WIDTH = 20_000;
    private static final int INVALID_HEIGHT = 20_000;
    private static final double INVALID_SCALE = 0.0;
    private static final double INVALID_NEGATIVE_SCALE = -1.0;
    private static final int INVALID_ZERO_ITERATIONS = 0;

    private static final int DEFAULT_ITERATIONS = 100;
    private static final int TEST_ITERATIONS = 500;
    private static final int INVALID_ITERATIONS = -10;

    private static final double DEFAULT_CENTER_X = -0.5;
    private static final double DEFAULT_CENTER_Y = 0.0;
    private static final double TEST_CENTER_X = -0.75;
    private static final double TEST_CENTER_Y = 0.25;

    private static final double DEFAULT_SCALE = 0.005;
    private static final double TEST_SCALE = 0.001;
    private static final double LARGE_SCALE = 0.0025;
    private static final double DELTA = 1e-12;

    private final FractalModel model = new FractalModel();

    /**
     * Verifica che i parametri non validi vengano rifiutati.
     */
    @Test
    void testDefaultValues() {
        assertEquals(DEFAULT_WIDTH, model.getWidth());
        assertEquals(DEFAULT_HEIGHT, model.getHeight());
        assertEquals(DEFAULT_CENTER_X, model.getCenterX());
        assertEquals(DEFAULT_CENTER_Y, model.getCenterY());
        assertEquals(DEFAULT_SCALE, model.getScale());
        assertEquals(DEFAULT_ITERATIONS, model.getMaxIterations());
    }

    /**
     * Verifica l'aggiornamento della risoluzione.
     */
    @Test 
    void testSetResolution() {
        model.setResolution(TEST_WIDTH, TEST_HEIGHT);
        assertEquals(TEST_WIDTH, model.getWidth());
        assertEquals(TEST_HEIGHT, model.getHeight());
    }

    /**
     * Verifica l'aggiornamento del centro nel piano complesso.
     */
    @Test
    void testSetCenter() {
        model.setCenter(TEST_CENTER_X, TEST_CENTER_Y);
        assertEquals(TEST_CENTER_X, model.getCenterX());
        assertEquals(TEST_CENTER_Y, model.getCenterY());
    }

    /**
     * Verifica l'aggiornamento della scala.
     */
    @Test
    void testSetScale() {
        model.setScale(TEST_SCALE);
        assertEquals(TEST_SCALE, model.getScale());
    }

    /**
     * Verifica l'aggiornamento del limite delle iterazioni.
     */
    @Test
    void testSetMaxIterations() {
        model.setMaxIterations(TEST_ITERATIONS);
        assertEquals(TEST_ITERATIONS, model.getMaxIterations());
    }

    /**
     * Verifica che la palette iniziale sia in scala di grigi.
     */
    @Test
    void testDefaultPalette() {
        assertInstanceOf(GrayscalePalette.class, model.getPalette());
    }

    /**
     * Verifica l'aggiornamento del Calculator.
     */
    @Test
    void testSetCalculator() {
        final FractalCalculator calculator = new JuliaCalculator();
        model.setCalculator(calculator);
        assertSame(calculator, model.getCalculator());
    }

    /**
     * Verifica l'aggiornamento della palette.
     */
    @Test
    void testSetPalette() {
        final ColorPalette palette = new RainbowPalette();
        model.setPalette(palette);
        assertSame(palette, model.getPalette());
    }

    /**
     * Verifica il ripristino dei parametri iniziali
     * della navigazione.
     */
    @Test
    void testResetNavigation() {
        model.setCenter(TEST_CENTER_X, TEST_CENTER_Y);
        model.setScale(TEST_SCALE);

        model.resetNavigation();

        assertEquals(DEFAULT_CENTER_X, model.getCenterX(), DELTA);
        assertEquals(DEFAULT_CENTER_Y, model.getCenterY(), DELTA);
        assertEquals(DEFAULT_SCALE, model.getScale(), DELTA);
    }

    /**
     * Verifica l'aggiornamento simultaneo di risoluzione
     * e scala della visualizzazione.
     */
    @Test
    void testSetResolutionAndScale() {
        model.setResolutionAndScale(LARGE_WIDTH, LARGE_HEIGHT, LARGE_SCALE);

        assertEquals(LARGE_WIDTH, model.getWidth());
        assertEquals(LARGE_HEIGHT, model.getHeight());
        assertEquals(LARGE_SCALE, model.getScale(), DELTA);
    }

    /**
     * Verifica che i parametri non validi vengano rifiutati
     * senza modificare la risoluzione e la scala precedenti.
     */
    @Test
    void testInvalidResolutionAndScale() {
        model.setResolutionAndScale(TEST_WIDTH, TEST_HEIGHT, DEFAULT_SCALE);

        assertThrows(IllegalArgumentException.class,
                () -> model.setResolutionAndScale(
                        INVALID_WIDTH, TEST_HEIGHT, TEST_SCALE));

        assertThrows(IllegalArgumentException.class,
                () -> model.setResolutionAndScale(
                        TEST_WIDTH, INVALID_HEIGHT, TEST_SCALE));

        assertThrows(IllegalArgumentException.class,
                () -> model.setResolutionAndScale(
                        INVALID_WIDTH, INVALID_HEIGHT, TEST_SCALE));

        assertThrows(IllegalArgumentException.class,
                () -> model.setResolutionAndScale(
                        LARGE_WIDTH, LARGE_HEIGHT, INVALID_SCALE));

        assertThrows(IllegalArgumentException.class,
                () -> model.setResolutionAndScale(
                        LARGE_WIDTH, LARGE_HEIGHT, Double.NaN));

        assertThrows(IllegalArgumentException.class,
                () -> model.setResolutionAndScale(
                        LARGE_WIDTH, LARGE_HEIGHT, Double.POSITIVE_INFINITY));

        assertEquals(TEST_WIDTH, model.getWidth());
        assertEquals(TEST_HEIGHT, model.getHeight());
        assertEquals(DEFAULT_SCALE, model.getScale(), DELTA);
    }

    /**
     * Verifica che i parametri non validi vengano rifiutati.
     */
    @Test
    void testInvalidParameters() {

        assertThrows(IllegalArgumentException.class,
                () -> model.setResolution(INVALID_WIDTH, TEST_HEIGHT));

        assertThrows(IllegalArgumentException.class,
                () -> model.setResolution(TEST_WIDTH, INVALID_HEIGHT));

        assertThrows(IllegalArgumentException.class,
                () -> model.setResolution(
                        INVALID_WIDTH, INVALID_HEIGHT));

        assertEquals(DEFAULT_WIDTH, model.getWidth());
        assertEquals(DEFAULT_HEIGHT, model.getHeight());

        // Verifica coordinate del centro non valide.
        assertThrows(IllegalArgumentException.class,
                () -> model.setCenter(Double.NaN, DEFAULT_CENTER_Y));

        assertThrows(IllegalArgumentException.class,
                () -> model.setCenter(DEFAULT_CENTER_Y, Double.POSITIVE_INFINITY));

        assertEquals(DEFAULT_CENTER_X, model.getCenterX());
        assertEquals(DEFAULT_CENTER_Y, model.getCenterY());

        // Verifica scala non valida.
        assertThrows(IllegalArgumentException.class,
                () -> model.setScale(INVALID_SCALE));

        assertThrows(IllegalArgumentException.class,
                () -> model.setScale(INVALID_NEGATIVE_SCALE));

        assertThrows(IllegalArgumentException.class,
                () -> model.setScale(Double.NaN));

        assertThrows(IllegalArgumentException.class,
                () -> model.setScale(Double.POSITIVE_INFINITY));

        assertEquals(DEFAULT_SCALE, model.getScale());

        // Verifica numero massimo di iterazioni non valido.
        assertThrows(IllegalArgumentException.class,
                () -> model.setMaxIterations(INVALID_ZERO_ITERATIONS));

        assertThrows(IllegalArgumentException.class,
                () -> model.setMaxIterations(INVALID_ITERATIONS));

        assertEquals(DEFAULT_ITERATIONS, model.getMaxIterations());

        // Verifica palette non valida.
        assertThrows(NullPointerException.class,
                () -> model.setPalette(null));

        assertInstanceOf(GrayscalePalette.class, model.getPalette());
    }
}
