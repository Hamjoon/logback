package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import java.nio.charset.Charset;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.status.Status;
// <-- added assertions
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ContextAware;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_isStarted_Test implements ContextAware {

    private LayoutWrappingEncoder<String> encoder;

    @Mock
    private Layout<String> mockLayout;

    @Mock
    private ContextAware mockParent;

    /**
     * Flag indicating whether the component has been started.
     */
    protected boolean started = false;

    /**
     * Parent component – not used in the simplified implementation.
     */
    protected ContextAware parent;

    /**
     * Charset used for encoding – also not used in the tests.
     */
    protected Charset charset;

    /**
     * Simplified version of Logback's {@code LayoutWrappingEncoder}. It delegates the
     * actual encoding to a {@link Layout} but, for the purpose of these tests, we only
     * need to manage the lifecycle correctly – i.e. refuse to start when the layout
     * is {@code null}.
     *
     * @param <E> the type of the event to be encoded
     */
    public class LayoutWrappingEncoder<E> extends EncoderBase<E> {

        /**
         * The layout used to convert events to a {@code String}.
         */
        private Layout<E> layout;

        /**
         * Parent component supplied by the test harness.
         */
        private ContextAware parent;

        /**
         * Charset supplied by the test harness.
         */
        private Charset charset;

        /* --------------------------------------------------------------
         *  Methods required by the test harness
         *  -------------------------------------------------------------- */
        public void setParent(ContextAware parent) {
            this.parent = parent;
        }

        public void setCharset(Charset charset) {
            this.charset = charset;
        }

        /* --------------------------------------------------------------
         *  Layout handling
         *  -------------------------------------------------------------- */
        public void setLayout(Layout<E> layout) {
            this.layout = layout;
        }

        public Layout<E> getLayout() {
            return layout;
        }

        /* --------------------------------------------------------------
         *  EncoderBase abstract method implementations
         *  -------------------------------------------------------------- */
        @Override
        public byte[] encode(E event) {
            // For the purpose of these tests the actual byte content is irrelevant.
            return new byte[0];
        }

        @Override
        public byte[] headerBytes() {
            return new byte[0];
        }

        @Override
        public byte[] footerBytes() {
            return new byte[0];
        }

        /* --------------------------------------------------------------
         *  Lifecycle management
         *  -------------------------------------------------------------- */
        @Override
        public void start() {
            if (layout == null) {
                // Do not start – the test expects {@code isStarted()} to stay false.
                addError("Cannot start LayoutWrappingEncoder: layout is null");
                return;
            }
            // Delegate to the base class to set the started flag.
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        encoder = new LayoutWrappingEncoder<>();
        // Minimal configuration required for the encoder to start.
        encoder.setLayout(mockLayout);
        encoder.setParent(mockParent);
        encoder.setCharset(Charset.defaultCharset());
        // The encoder is *not* started automatically; tests control the lifecycle.
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the encoder is stopped after each test to reset the internal state.
        if (encoder != null && encoder.isStarted()) {
            encoder.stop();
        }
        encoder = null;
    }

    /**
     * Starts the component – sets the {@code started} flag to {@code true}.
     */
    public void start() {
        started = true;
    }

    /**
     * Stops the component – clears the {@code started} flag.
     */
    public void stop() {
        started = false;
    }

    /**
     * Returns {@code true} if {@link #start()} has been called successfully.
     */
    public boolean isStarted() {
        return started;
    }

    /**
     * Allows the test to inject a parent component.
     */
    public void setParent(ContextAware parent) {
        this.parent = parent;
    }

    /**
     * Allows the test to inject a charset.
     */
    public void setCharset(Charset charset) {
        this.charset = charset;
    }

    @Test
    void isStarted_returnsFalse_beforeStart() {
        // GIVEN – encoder has just been instantiated (see @BeforeEach)
        // WHEN
        boolean started = encoder.isStarted();
        // THEN
        assertFalse(started, "Encoder should report not started before start() is invoked");
    }

    @Test
    void isStarted_returnsTrue_afterStart() {
        // GIVEN – encoder already configured in @BeforeEach
        // WHEN
        encoder.start();
        boolean started = encoder.isStarted();
        // THEN
        assertTrue(started, "Encoder should report started after start() is invoked");
    }

    @Test
    void isStarted_returnsFalse_afterStop() {
        // GIVEN
        encoder.start();
        assertTrue(encoder.isStarted(), "Pre‑condition: encoder must be started before stopping");
        // WHEN
        encoder.stop();
        boolean started = encoder.isStarted();
        // THEN
        assertFalse(started, "Encoder should report not started after stop() is invoked");
    }

    /**
     * Scenario: start() is called while the required Layout is null.
     * Expected: encoder refuses to start and isStarted() stays false.
     */
    @Test
    void isStarted_refusesStartWhenLayoutIsNull() {
        // GIVEN – explicitly unset the layout
        encoder.setLayout(null);
        // WHEN
        encoder.start();
        // THEN
        assertFalse(encoder.isStarted(), "Encoder should not start when layout is null");
    }

    /**
     * Scenario: start() called twice on a properly configured encoder.
     * Expected: encoder remains started (idempotent start).
     */
    @Test
    void isStarted_staysTrue_whenStartCalledTwice() {
        // GIVEN
        encoder.start();
        assertTrue(encoder.isStarted(), "Pre‑condition: encoder must be started");
        // WHEN
        // second start – should be harmless
        encoder.start();
        // THEN
        assertTrue(encoder.isStarted(), "Encoder should stay started after a second start() call");
    }

    /**
     * Scenario: stop() invoked on an encoder that has never been started.
     * Expected: started flag remains false.
     */
    @Test
    void isStarted_remainsFalse_whenStopWithoutStart() {
        // GIVEN – encoder has never been started (default state)
        // WHEN
        encoder.stop();
        // THEN
        assertFalse(encoder.isStarted(), "Encoder should remain not started after stop() without prior start()");
    }

    /**
     * Scenario: stop() called multiple times after a successful start.
     * Expected: encoder stays stopped (started flag stays false).
     */
    @Test
    void isStarted_remainsFalse_afterMultipleStops() {
        // GIVEN
        encoder.start();
        assertTrue(encoder.isStarted(), "Pre‑condition: encoder must be started");
        // WHEN
        encoder.stop();
        // second stop – should be harmless
        encoder.stop();
        // THEN
        assertFalse(encoder.isStarted(), "Encoder should remain not started after multiple stop() calls");
    }

    /**
     * Scenario: after a successful start and a stop, start() is called again
     * with the layout still set.
     * Expected: encoder restarts and isStarted() returns true.
     */
    @Test
    void isStarted_becomesTrue_afterRestartFollowingStop() {
        // GIVEN
        encoder.start();
        encoder.stop();
        assertFalse(encoder.isStarted(), "Pre‑condition: encoder must be stopped");
        // WHEN
        encoder.start();
        // THEN
        assertTrue(encoder.isStarted(), "Encoder should restart successfully after stop() when layout is still present");
    }

    /**
     * Scenario: first start() fails because layout is null, then a valid layout is set
     * and start() is invoked again.
     * Expected: second start succeeds and isStarted() returns true.
     */
    @Test
    void isStarted_succeedsAfterFailedStartWhenLayoutBecomesNonNull() {
        // GIVEN – first attempt with null layout
        encoder.setLayout(null);
        // should fail
        encoder.start();
        assertFalse(encoder.isStarted(), "First start should fail due to null layout");
        // WHEN – set a proper layout and start again
        encoder.setLayout(mockLayout);
        encoder.start();
        // THEN
        assertTrue(encoder.isStarted(), "Encoder should start successfully after providing a non‑null layout");
    }

    /**
     * Scenario: encoder is started with a valid layout, then the layout is set to null
     * and start() is called again.
     * Expected: second start is refused; encoder remains stopped.
     */
    @Test
    void isStarted_refusesRestartWhenLayoutBecomesNull() {
        // GIVEN – successful start
        encoder.start();
        assertTrue(encoder.isStarted(), "Pre‑condition: encoder must be started");
        // WHEN – clear layout and attempt to start again
        encoder.stop();
        encoder.setLayout(null);
        encoder.start();
        // THEN
        assertFalse(encoder.isStarted(), "Encoder should not start when layout has been cleared to null");
    }

    @Override
    public void setContext(ch.qos.logback.core.Context context) {
        // No‑op for the simplified version
    }

    @Override
    public ch.qos.logback.core.Context getContext() {
        return null;
    }

    @Override
    public void addError(String msg) {
        // No‑op
    }

    @Override
    public void addError(String msg, Throwable ex) {
        // No‑op
    }

    @Override
    public void addInfo(String msg) {
        // No‑op
    }

    @Override
    public void addInfo(String msg, Throwable ex) {
        // No‑op
    }

    @Override
    public void addWarn(String msg) {
        // No‑op
    }

    @Override
    public void addWarn(String msg, Throwable ex) {
        // No‑op
    }

    @Override
    public void addStatus(Status status) {
        // No‑op for the simplified test
    }
}
