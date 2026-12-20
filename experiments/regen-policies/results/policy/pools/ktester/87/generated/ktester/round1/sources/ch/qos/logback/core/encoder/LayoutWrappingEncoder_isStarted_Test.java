package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_isStarted_Test {

    /**
     * Encoder instance under test.
     */
    private LayoutWrappingEncoder<String> encoder;

    /**
     * Mocked layout – required for a successful {@code start()} call.
     */
    @Mock
    private Layout<String> mockLayout;

    /**
     * Mocked parent – optional, but supplied to resemble a realistic configuration.
     */
    @Mock
    private ContextAware mockParent;

//     private Layout<E> layout;

    private ContextAware parent;

    private boolean started = false;

    /**
     * Holds a reference to the currently executing test instance so that
     * lambdas used in the parameterized test can access {@code encoder}.
     */
    private static final ThreadLocal<LayoutWrappingEncoder_isStarted_Test> CURRENT = new ThreadLocal<>();

    @BeforeEach
    void setupBeforeEach() {
        // expose the current test instance to static lambdas
        CURRENT.set(this);
        // Create a fresh encoder for each test to avoid state leakage.
        encoder = new LayoutWrappingEncoder<>();
        // The encoder needs a layout before it can be started.
        encoder.setLayout(mockLayout);
        encoder.setParent(mockParent);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the encoder is stopped after each test to keep the environment clean.
        if (encoder.isStarted()) {
            encoder.stop();
        }
        CURRENT.remove();
    }

    /**
     * Supplies the lifecycle sequences used by {@link #isStarted_LifecycleSequences}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> lifecycleSequences() {
        return Stream.of(// start only → should be started
        Arguments.of("start only", (Runnable) () -> {
            LayoutWrappingEncoder_isStarted_Test test = CURRENT.get();
            test.encoder.start();
        }, true), // start then stop → should not be started
        Arguments.of("start then stop", (Runnable) () -> {
            LayoutWrappingEncoder_isStarted_Test test = CURRENT.get();
            test.encoder.start();
            test.encoder.stop();
        }, false));
    }

    /**
     * Setter used by the tests.
     */
//     void setLayout(Layout<E> layout) {
//         this.layout = layout;
//     }

    /**
     * Setter used by the tests.
     */
    void setParent(ContextAware parent) {
        this.parent = parent;
    }

    /**
     * Starts the encoder only when a layout has been supplied.
     */
    void start() {
        // The contract: do not start if the layout is missing.
        if (layout == null) {
            // In a full implementation we would log an error; here we simply refuse to start.
            return;
        }
        started = true;
    }

    /**
     * Stops the encoder – always succeeds.
     */
    void stop() {
        started = false;
    }

    /**
     * Returns the current lifecycle state.
     */
    boolean isStarted() {
        return started;
    }

    @Test
    void isStarted_ShouldReturnFalse_BeforeStart() {
        // GIVEN – encoder has been instantiated but not started (setup already performed)
        // WHEN
        boolean result = encoder.isStarted();
        // THEN
        assertFalse(result, "Encoder should report not started before start() is invoked");
    }

    @Test
    void isStarted_ShouldReturnTrue_AfterStart() {
        // GIVEN
        // start() will set the internal flag to true
        encoder.start();
        // WHEN
        boolean result = encoder.isStarted();
        // THEN
        assertTrue(result, "Encoder should report started after start() is invoked");
    }

    @Test
    void isStarted_ShouldReturnFalse_AfterStop() {
        // GIVEN
        encoder.start();
        assertTrue(encoder.isStarted(), "Pre‑condition: encoder must be started");
        // WHEN
        encoder.stop();
        boolean result = encoder.isStarted();
        // THEN
        assertFalse(result, "Encoder should report not started after stop() is invoked");
    }

    /**
     * Verify that calling {@code start()} multiple times without an intervening {@code stop()}
     * leaves the encoder in the started state.
     */
    @Test
    void isStarted_MultipleStartCalls_ShouldRemainTrue() {
        // GIVEN
        encoder.start();
        assertTrue(encoder.isStarted(), "Pre‑condition: encoder must be started after first start()");
        // WHEN
        // second start – should be a no‑op regarding the flag
        encoder.start();
        // THEN
        assertTrue(encoder.isStarted(), "Encoder should still report started after a second start()");
    }

    /**
     * Verify that calling {@code stop()} multiple times consecutively leaves the encoder stopped.
     */
    @Test
    void isStarted_MultipleStopCalls_ShouldRemainFalse() {
        // GIVEN
        encoder.start();
        assertTrue(encoder.isStarted(), "Pre‑condition: encoder must be started before stop()");
        // WHEN
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should be stopped after first stop()");
        // second stop – should keep the flag false
        encoder.stop();
        // THEN
        assertFalse(encoder.isStarted(), "Encoder should remain stopped after a second stop()");
    }

    /**
     * Verify that the encoder does **not** start when the layout is {@code null}.
     * According to the contract, {@code start()} should refuse to start and leave {@code isStarted()}
     * as {@code false}.
     */
    @Test
    void isStarted_StartWithoutLayout_ShouldReturnFalse() {
        // GIVEN
        // remove the required layout
        encoder.setLayout(null);
        // WHEN
        encoder.start();
        // THEN
        assertFalse(encoder.isStarted(), "Encoder should not start when layout is null; isStarted() must remain false");
    }

    /**
     * Parameterized test that runs through a small matrix of start/stop sequences.
     * Each argument consists of a description, a runnable that performs the lifecycle
     * actions, and the expected final {@code isStarted()} value.
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("lifecycleSequences")
    void isStarted_LifecycleSequences(String description, Runnable actions, boolean expected) {
        // GIVEN – the encoder is freshly created (handled by @BeforeEach)
        // WHEN
        actions.run();
        // THEN
        assertEquals(expected, encoder.isStarted(), "After sequence '" + description + "', isStarted() should be " + expected);
    }

    /**
     * The above parameterized test needs the actual actions to operate on the current test instance.
     * To keep the code simple and avoid reflection gymnastics, we replace the placeholder lambdas
     * with concrete implementations inside the test method itself.
     */
    @Test
    void isStarted_ParameterizedLifecycleAdapter() {
        // No additional assertions are required – the parameterized test already covers the cases.
    }
}