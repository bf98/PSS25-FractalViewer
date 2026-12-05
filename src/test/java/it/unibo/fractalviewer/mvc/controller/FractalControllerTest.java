package it.unibo.fractalviewer.mvc.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import it.unibo.fractalviewer.mvc.model.FractalCalculator;
import it.unibo.fractalviewer.mvc.model.JuliaCalculator;

import it.unibo.fractalviewer.mvc.model.FractalModel;
import it.unibo.fractalviewer.mvc.model.FractalRenderer;

import it.unibo.fractalviewer.mvc.model.ColorPalette;
import it.unibo.fractalviewer.mvc.model.RainbowPalette;

import java.util.function.Supplier;

/**
 * Test della classe FractalController.
 *
 * <p>Verifica il coordinamento tra FractalModel e FractalRenderer
 * e l'aggiornamento dei parametri della visualizzazione.
 */
class FractalControllerTest {

  /** Numero di iterazioni restituito dal calculator fittizio. */
  private static final int FAKE_ITERATIONS = 5;
  /** Colore utilizzato nei test. */
  private static final int EXPECTED_RED = 0xFFFF0000;
  /** Tolleranza assoluta per il confronto dei valori double nei test. */
  private static final double TOLERANCE = 1e-12;

  /** Parte reale del centro predefinito della visualizzazione. */
  private static final double DEFAULT_CENTER_X = -0.5;
  /** Parte immaginaria del centro predefinito della visualizzazione. */
  private static final double DEFAULT_CENTER_Y = 0.0;
  /** Scala predefinita della visualizzazione. */
  private static final double DEFAULT_SCALE = 0.005;

  // Utilizziamo un calculator fittizio in modo da verificare esclusivamente
  // il comportamento di FractalController, escludendo così possibili casi speciali legati a 
  // Mandelbrot, Julia etc (vedi: "test double", "test stub").
  private final FractalCalculator calculator = (real, imaginary, maxIterations) -> FAKE_ITERATIONS;
  private final FractalModel model = new FractalModel();
  private final FractalRenderer renderer = new FractalRenderer();
  private final FractalController controller = new FractalController(model, renderer);

  /**
   * Imposta il calculator del Model prima di ogni test.
   */
  @BeforeEach
  void setup() {
    model.setCalculator(calculator);
  }

  /**
   * Verifica che il costruttore rifiuti argomenti NULL.
   */
  @Test
  void testConstructor() {
    assertThrows(NullPointerException.class,
        () -> new FractalController(null, renderer));
    assertThrows(NullPointerException.class,
        () -> new FractalController(model, null));
    assertThrows(NullPointerException.class,
        () -> new FractalController(null, null));
  }

  /**
   * Verifica la generazione dell'immagine utilizzando
   * i parametri conservati nel FractalModel.
   */
  @Test
  void testRender() {
    final int width = 200;
    final int height = 100;
    final int expectedColor = 0xFF0C0C0C;

    controller.setResolution(width, height);
    final int[] pixels = controller.render();

    assertNotNull(pixels);
    assertEquals(width * height, pixels.length);

    assertEquals(expectedColor, pixels[0]);
  }

  /**
   * Verifica che il rendering preparato utilizzi
   * la configurazione presente al momento della richiesta,
   * anche se il FractalModel viene modificato successivamente.
   */
  @Test
  void testPrepareRender() {
    final int width = 100;
    final int height = 100;
    final double scale = 0.005;
    final int maxIterations = 100;

    controller.setResolution(width, height);
    controller.setScale(scale);
    controller.setMaxIterations(maxIterations);

    // Ottiene i parametri iniziali.
    final Supplier<int[]> operation = controller.prepareRender();

    final int newWidth = 200;
    final int newHeight = 200;
    final double newScale = 0.001;
    final int newMaxIterations = 500;

    // Modifica i parametri prima di eseguire il rendering.
    controller.setResolution(newWidth, newHeight);
    controller.setScale(newScale);
    controller.setMaxIterations(newMaxIterations);

    final int[] pixels = operation.get();

    // Controlliamo se il rendering abbia utilizzato la 
    // risoluzione originale.
    assertEquals(width * height, pixels.length);
  }

  /**
   * Verifica che il renderer utilizzi la palette corrente del FractalModel.
   */
  @Test
  void testRenderPalette() {
    controller.setResolution(2, 2);

    controller.setPalette(
        new ColorPalette() {
          @Override
          public int colorFor(final int iterations, final int maxIterations) {
            return EXPECTED_RED;
          }

          @Override
          public String getName() {
            return "Palette";
          }
        }
        );

    final int[] pixels = controller.render();

    for (final int pixel : pixels) {
      assertEquals(EXPECTED_RED, pixel);
    }
  }

  /**
   * Verifica l'aggiornamento del centro della visualizzazione
   * in seguito allo spostamento del frattale.
   */
  @Test
  void testPan() {
    final double centerX = DEFAULT_CENTER_X;
    final double centerY = DEFAULT_CENTER_Y;
    final double scale = DEFAULT_SCALE;

    controller.setCenter(centerX, centerY);
    controller.setScale(scale);

    final double deltaX = 100.0;
    final double deltaY = 50.0;

    controller.pan(deltaX, deltaY);

    // expectedCenterX = -0.5 - 100 * 0.005 == -1
    final double expectedCenterX = centerX - deltaX * scale;
    // expectedCenterY = 0.0 + 50 * 0.005 == 0.25
    final double expectedCenterY = centerY + deltaY * scale;

    assertEquals(expectedCenterX, model.getCenterX(), TOLERANCE);
    assertEquals(expectedCenterY, model.getCenterY(), TOLERANCE);
  }

  /**
   * Verifica la riduzione della scala
   * in seguito a un ingrandimento del frattale.
   */
  @Test
  void testZoomIn() {
    final int width = 640;
    final int height = 480;
    final double scale = 0.005;

    controller.setResolution(width, height);
    controller.setScale(scale);

    final double zoomFactor = 2.0;

    controller.zoom(zoomFactor);

    // newScale = scale / zoomFactor
    // newScale = 0.005 / 2 == 0.0025
    final double newScale = scale / zoomFactor;

    assertEquals(newScale, model.getScale(), TOLERANCE);
  }

  /**
   * Verifica l'aumento della scala in seguito
   * a una riduzione dell'ingrandimento del frattale.
   */
  @Test
  void testZoomOut() {
    final int width = 640;
    final int height = 480;
    final double scale = 0.005;

    controller.setResolution(width, height);
    controller.setScale(scale);

    final double zoomFactor = 2.0;

    controller.zoom(zoomFactor);

    // newScale = scale / zoomFactor
    // newScale = 0.005 / 0.5 == 0.010
    final double newScale = scale / zoomFactor;

    assertEquals(newScale, model.getScale(), TOLERANCE);
  }

  /**
   * Verifica che fattori di zoom non validi vengano
   * rifiutati senza alterare lo stato del FractalModel.
   */
  @Test
  void testInvalidZoom() {
    final double prevScale = model.getScale();

    assertThrows(IllegalArgumentException.class,
        () -> controller.zoom(0));
    assertThrows(IllegalArgumentException.class,
        () -> controller.zoom(-1));
    assertThrows(IllegalArgumentException.class,
        () -> controller.zoom(Double.NaN));
    assertThrows(IllegalArgumentException.class,
        () -> controller.zoom(Double.POSITIVE_INFINITY));

    assertEquals(prevScale, model.getScale());
  }

  /**
   * Verifica l'aggiornamento della risoluzione.
   */
  @Test
  void testSetResolution() {
    final int width = 800;
    final int height = 600;
    controller.setResolution(width, height);

    assertEquals(width, model.getWidth());
    assertEquals(height, model.getHeight());
    assertEquals(width * height, controller.render().length);
  }

  /**
   * Verifica l'aggiornamento del centro 
   * della visualizzazione.
   */
  @Test
  void testSetCenter() {
    final double centerX = -0.75;
    final double centerY = 0.25;
    controller.setCenter(centerX, centerY);

    assertEquals(centerX, model.getCenterX());
    assertEquals(centerY, model.getCenterY());
  }

  /**
   * Verifica l'aggiornamento della scala.
   */
  @Test
  void testSetScale() {
    final double scale = 0.001;
    controller.setScale(scale);

    assertEquals(scale, model.getScale());
  }

  /**
   * Verifica l'aggiornamento del numero massimo
   * di iterazioni consentite.
   */
  @Test
  void testSetMaxIterations() {
    final int maxIterations = 500;
    controller.setMaxIterations(maxIterations);

    assertEquals(maxIterations, model.getMaxIterations());
  }

  /**
   * Verifica l'aggiornamento della palette attraverso il FractalController.
   */
  @Test
  void testSetPalette() {
    final ColorPalette palette = new RainbowPalette();
    controller.setPalette(palette);
    assertSame(palette, model.getPalette());
  }

  /**
   * Verifica l'aggiornamento del Calculator attraverso il FractalController.
   */
  @Test
  void testSetCalculator() {
    final FractalCalculator newCalculator = new JuliaCalculator();
    controller.setCalculator(newCalculator);
    assertSame(newCalculator, model.getCalculator());
  }

  /**
   * Verifica che il FractalController rifiuti un Calculator nullo
   * senza sovrascrivere quello precedentemente impostato.
   */
  @Test
  void testNullCalculator() {
    final FractalCalculator prevCalculator = model.getCalculator();
    assertThrows(NullPointerException.class, () -> controller.setCalculator(null));
    assertSame(prevCalculator, model.getCalculator());
  }

  /**
   * Verifica il ripristino della navigazione 
   * attraverso il FractalController.
   */
  @Test
  void testResetNavigation() {
    final double centerX = 1.0;
    final double centerY = 2.0;
    final double scale = 0.001;

    controller.setCenter(centerX, centerY);
    controller.setScale(scale);

    controller.resetNavigation();

    assertEquals(DEFAULT_CENTER_X, model.getCenterX(), TOLERANCE);
    assertEquals(DEFAULT_CENTER_Y, model.getCenterY(), TOLERANCE);
    assertEquals(DEFAULT_SCALE, model.getScale(), TOLERANCE);
  }

  /**
   * Verifica l'adattamento della scala in seguito
   * a una modifica della risoluzione.
   */
  @Test
  void testResizeVisualization() {
    final int width = 640;
    final int height = 480;
    final double scale = DEFAULT_SCALE;

    controller.setResolution(width, height);
    controller.setScale(scale);

    final int newWidth = width * 2;
    final int newHeight = height * 2;

    controller.resizeVisualization(newWidth, newHeight);

    assertEquals(newWidth, model.getWidth());
    assertEquals(newHeight, model.getHeight());

    // newScale = scale * max(width / newWidth, height / newHeight)
    // newScale = 0.005 * max(640 / 1280, 480 / 960) == 0.0025
    final double newScale = scale * Math.max(640.0 / 1280.0, 480.0 / 960.0);
    assertEquals(newScale, model.getScale());
  }

  /**
   * Verifica che il FractalController rifiuti parametri non validi
   * senza alterare lo stato del FractalModel.
   */
  @Test
  void testInvalidParameters() {
    final int width = 640;
    final int height = 480;
    final double centerX = DEFAULT_CENTER_X;
    final double centerY = DEFAULT_CENTER_Y;
    final double scale = DEFAULT_SCALE;
    final int maxIterations = 100;

    final int newWidth = 0;
    final int newHeight = 600;
    assertThrows(IllegalArgumentException.class,
        () -> controller.setResolution(newWidth, newHeight));

    final double newCenterX = Double.NaN;
    final double newCenterY = 0;
    assertThrows(IllegalArgumentException.class,
        () -> controller.setCenter(newCenterX, newCenterY));

    final double newScale = -1;
    assertThrows(IllegalArgumentException.class,
        () -> controller.setScale(newScale));

    final int newMaxIterations = 0;
    assertThrows(IllegalArgumentException.class,
        () -> controller.setMaxIterations(newMaxIterations));

    assertEquals(width, model.getWidth());
    assertEquals(height, model.getHeight());

    assertEquals(centerX, model.getCenterX());
    assertEquals(centerY, model.getCenterY());

    assertEquals(scale, model.getScale());
    assertEquals(maxIterations, model.getMaxIterations());
  }
}
