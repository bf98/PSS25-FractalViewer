package it.unibo.fractalviewer.mvc.model;

import java.util.Objects;

/**
 * Conserva i parametri della visualizzazione corrente del frattale
 * (risoluzione dell'immagine, centro nel piano complesso, scala,
 * numero massimo di iterazioni consentite).
 */
public final class FractalModel {

  private static final int DEFAULT_WIDTH = 640;
  private static final int DEFAULT_HEIGHT = 480;

  private static final long MAX_PIXELS = 10_000_000L;

  private static final double DEFAULT_CENTER_X = -0.5;
  private static final double DEFAULT_CENTER_Y = 0.0;
  private static final double DEFAULT_SCALE = 0.005;

  private int width = DEFAULT_WIDTH;
  private int height = DEFAULT_HEIGHT;

  private double centerX = DEFAULT_CENTER_X;
  private double centerY = DEFAULT_CENTER_Y;
  private double scale = DEFAULT_SCALE; 

  private int maxIterations = 100;

  private FractalCalculator calculator = new MandelbrotCalculator();
  private ColorPalette palette = new GrayscalePalette();

  /**
   * Ripristina i parametri iniziali della navigazione.
   */
  public void resetNavigation() {
    this.centerX = DEFAULT_CENTER_X;
    this.centerY = DEFAULT_CENTER_Y;
    this.scale = DEFAULT_SCALE;
  }

  /**
   * Aggiorna la risoluzione dell'immagine.
   *
   * @param newWidth La larghezza dell'immagine.
   * @param newHeight L'altezza dell'immagine.
   * @throws IllegalArgumentException Se la risoluzione non è valida.
   */
  public void setResolution(final int newWidth, final int newHeight) {
    if (newWidth <= 0 || newHeight <= 0 || (long) newWidth * newHeight > MAX_PIXELS) {
      throw new IllegalArgumentException("La risoluzione deve essere positiva.");
    }
    this.width = newWidth;
    this.height = newHeight;
  }

  /**
   * Aggiorna il centro della visualizzazione nel piano complesso.
   *
   * @param newCenterX La coordinata reale del centro.
   * @param newCenterY La coordinata immaginaria del centro.
   */
  public void setCenter(final double newCenterX, final double newCenterY) {
    if (!Double.isFinite(newCenterX) || !Double.isFinite(newCenterY)) {
      throw new IllegalArgumentException("Coordinate del centro non valide.");
    }
    this.centerX = newCenterX;
    this.centerY = newCenterY;
  }

  /**
   * Aggiorna la scala della visualizzazione.
   *
   * @param newScale La dimensione di un pixel nel piano complesso.
   */
  public void setScale(final double newScale) {
    if (!Double.isFinite(newScale) || newScale <= 0) {
      throw new IllegalArgumentException("La scala deve essere positiva e finita.");
    }
    this.scale = newScale;
  }

  /**
   * Aggiorna contemporaneamente risoluzione e scala della visualizzazione.
   *
   * @param newWidth La larghezza dell'immagine.
   * @param newHeight L'altezza dell'immagine.
   * @param newScale La dimensione di un pixel nel piano complesso.
   * @throws IllegalArgumentException Se i parametri non sono validi.
   */
  public void setResolutionAndScale(final int newWidth, final int newHeight, final double newScale) {
    if (newWidth <= 0 || newHeight <= 0 || (long) newWidth * newHeight > MAX_PIXELS 
        || !Double.isFinite(newScale) || newScale <= 0) {
          throw new IllegalArgumentException("Risoluzione o scala non valida.");
        }
    this.width = newWidth;
    this.height = newHeight;
    this.scale = newScale;
  }

  /**
   * Aggiorna il numero massimo di iterazioni consentite.
   *
   * @param maxIterations Il numero massimo di iterazioni consentite.
   */
  public void setMaxIterations(final int maxIterations) {
    if (maxIterations <= 0) {
      throw new IllegalArgumentException("Il numero di iterazioni deve essere positivo.");
    }
    this.maxIterations = maxIterations;
  }

  /**
   * Aggiorna il FractalCalculator utilizzato nella visualizzazione, 
   * quindi la tipologia di frattale mostrata.
   *
   * @param calculator Il nuovo Calculator.
   * @throws NullPointerException Se il Calculator è NULL.
   */
  public void setCalculator(final FractalCalculator calculator) {
    this.calculator = Objects.requireNonNull(calculator);
  }

  /**
   * Aggiorna la palette utilizzata per la visualizzazione.
   *
   * @param palette La nuova palette di colori.
   * @throws NullPointerException Se la palette è NULL.
   */
  public void setPalette(final ColorPalette palette) {
    this.palette = Objects.requireNonNull(palette);
  }

  /**
   * Restituisce la larghezza della visualizzazione.
   *
   * @return La larghezza della visualizzazione.
   */
  public int getWidth() {
    return this.width;
  }

  /**
   * Restituisce l'altezza della visualizzazione.
   *
   * @return L'altezza della visualizzazione.
   */
  public int getHeight() {
    return this.height;
  }

  /**
   * Restituisce la parte reale del centro della visualizzazione.
   *
   * @return La parte reale del centro della visualizzazione.
   */
  public double getCenterX() {
    return this.centerX;
  }

  /**
   * Restituisce la parte immaginaria del centro della visualizzazione.
   *
   * @return La parte immaginaria del centro della visualizzazione.
   */
  public double getCenterY() {
    return this.centerY;
  }

  /**
   * Restituisce la scala della visualizzazione.
   *
   * @return La scala della visualizzazione.
   */
  public double getScale() {
    return this.scale;
  }

  /**
   * Restituisce il numero massimo di iterazioni.
   *
   * @return Il numero massimo di iterazioni.
   */
  public int getMaxIterations() {
    return this.maxIterations;
  }

  /**
   * Restituisce il calculator utilizzato per generare il frattale.
   *
   * @return Il calculator del frattale.
   */
  public FractalCalculator getCalculator() {
    return this.calculator;
  }

  /**
   * Restituisce la palette utilizzata per la visualizzazione.
   *
   * @return La palette cromatica corrente.
   */
  public ColorPalette getPalette() {
    return this.palette;
  }
}
