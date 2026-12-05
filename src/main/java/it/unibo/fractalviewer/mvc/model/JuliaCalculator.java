package it.unibo.fractalviewer.mvc.model;

/**
 * Implementa l'algoritmo di calcolo dell'insieme di Julia.
 * 
 * <p>
 * L'algoritmo utilizza la successione z(n+1) = z(n)^2 + c,
 * con z(0) equivalente al punto del piano complesso da analizzare
 * e c costante.
 * 
 * <p>
 * Il calcolo termina quando il modulo al quadrato di z supera
 * il valore 4 oppure quando viene raggiunto il numero massimo
 * di iterazioni consentite.
 */
public final class JuliaCalculator implements FractalCalculator {

    /** Raggio di fuga al quadrato utilizzato per rilevare la divergenza. */
    private static final double ESCAPE_RADIUS_SQUARED = 4.0;

    /** Parte reale predefinita della costante complessa c. */
    private static final double DEFAULT_C_REAL = -0.7;

    /** Parte immaginaria predefinita della costante complessa c. */
    private static final double DEFAULT_C_IMAGINARY = 0.270_15;

    /** Componente reale della costante complessa c. */
    private final double cReal;

    /** Componente immaginaria della costante complessa c. */
    private final double cImaginary;

    /**
     * Costruisce un calcolatore di Julia con i parametri predefiniti.
     */
    public JuliaCalculator() {
        this(DEFAULT_C_REAL, DEFAULT_C_IMAGINARY);
    }

    /**
     * Costruisce un calcolatore di Julia con una costante complessa specifica.
     *
     * @param cReal la componente reale della costante complessa.
     * @param cImaginary la componente immaginaria della costante complessa.
     */
    public JuliaCalculator(final double cReal, final double cImaginary) {
        this.cReal = cReal;
        this.cImaginary = cImaginary;
    }

    /**
     * Calcola il numero di iterazioni per un punto del piano complesso.
     *
     * <p>
     * Il metodo applica la successione di Julia finché il punto
     * non supera il raggio di fuga oppure viene raggiunto il limite
     * massimo di iterazioni.
     *
     * @param real la componente reale del punto complesso.
     * @param imaginary la componente immaginaria del punto complesso.
     * @param maxIterations il numero massimo di iterazioni consentite.
     * @return il numero di iterazioni eseguite prima della fuga
     *         o del raggiungimento del limite massimo.
     * @throws IllegalArgumentException se i parametri non sono validi.
     */
    @Override
    public int calculate(final double real, final double imaginary,
            final int maxIterations) {
        if (!Double.isFinite(real) || !Double.isFinite(imaginary)
                || maxIterations <= 0) {
            throw new IllegalArgumentException(
                    "Parametri di calcolo non validi.");
        }

        double zReal = real;
        double zImaginary = imaginary;
        int iterations = 0;

        while (iterations < maxIterations) {
            final double nextReal =
                    zReal * zReal - zImaginary * zImaginary + cReal;
            final double nextImaginary =
                    2.0 * zReal * zImaginary + cImaginary;

            zReal = nextReal;
            zImaginary = nextImaginary;
            iterations++;

            if (zReal * zReal + zImaginary * zImaginary
                    > ESCAPE_RADIUS_SQUARED) {
                break;
            }
        }

        return iterations;
    }
}
