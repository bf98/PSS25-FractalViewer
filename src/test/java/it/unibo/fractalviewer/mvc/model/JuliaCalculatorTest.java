package it.unibo.fractalviewer.mvc.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * Test della classe JuliaCalculator.
 *
 * <p>
 * Verifica il corretto funzionamento dell'algoritmo
 * di calcolo dell'insieme di Julia.
 */
public class JuliaCalculatorTest {

    /** Numero massimo di iterazioni utilizzato nei test. */
    private static final int MAX_ITERATIONS = 100;

    /** Numero ridotto di iterazioni utilizzato nel test specifico. */
    private static final int SMALL_ITERATION_LIMIT = 5;

    /** Calcolatore di Julia utilizzato nei test. */
    private final FractalCalculator calculator =
            new JuliaCalculator(0.0, 0.0);

    /**
     * Verifica che l'origine non superi il raggio di fuga.
     */
    @Test
    void testOrigin() {
        assertEquals(
                MAX_ITERATIONS,
                calculator.calculate(0.0, 0.0, MAX_ITERATIONS)
        );
    }

    /**
     * Verifica che un punto interno all'insieme
     * raggiunga il numero massimo di iterazioni.
     */
    @Test
    void testInternalPoint() {
        assertEquals(
                MAX_ITERATIONS,
                calculator.calculate(-1.0, 0.0, MAX_ITERATIONS)
        );
    }

    /**
     * Verifica che un punto esterno all'insieme
     * superi il raggio di fuga alla prima iterazione.
     */
    @Test
    void testExternalPoint() {
        assertEquals(
                1,
                calculator.calculate(3.0, 3.0, MAX_ITERATIONS)
        );
    }

    /**
     * Verifica che il calcolo termini quando viene
     * raggiunto il numero massimo di iterazioni.
     */
    @Test
    void testMaxIterations() {
        assertEquals(
                SMALL_ITERATION_LIMIT,
                calculator.calculate(
                        0.0,
                        0.0,
                        SMALL_ITERATION_LIMIT
                )
        );
    }

    /**
     * Verifica che un numero massimo di iterazioni
     * non positivo venga rifiutato.
     */
    @Test
    void testInvalidIterations() {
        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(0.0, 0.0, 0)
        );
    }

    /**
     * Verifica che coordinate non finite, come NaN e infinito,
     * generino un'eccezione.
     */
    @Test
    void testInvalidCoordinates() {
        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        Double.NaN,
                        0.0,
                        MAX_ITERATIONS
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        0.0,
                        Double.POSITIVE_INFINITY,
                        MAX_ITERATIONS
                )
        );
    }
}
