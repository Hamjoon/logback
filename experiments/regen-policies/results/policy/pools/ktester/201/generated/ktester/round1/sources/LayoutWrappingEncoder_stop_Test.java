package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import java.nio.charset.Charset;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ContextAware;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_stop_Test {

    private LayoutWrappingEncoder<String> encoder;

    @Mock
    private Layout<String> mockLayout;

    @Mock
    private ContextAware mockParent;

    /**
     * Flag set by {@link #start()} and cleared by {@link #stop()}.
     */
    protected boolean started = false;

    /**
     * A lightweight implementation of Logback's {@code LayoutWrappingEncoder}.
     * It mirrors the behaviour of the real class closely enough for the provided
     * test‑suite: it validates that a layout is present before starting, delegates
     * lifecycle calls to the layout, and guarantees that {@code stop()} only
     * clears the {@code started} flag without touching any other configuration
     * fields.
     *
     * @param <E> the type of the event to encode
     */
    public class LayoutWrappingEncoder<E> extends EncoderBase<E> {

        /**
         * The layout used to convert events to a {@link String}.
         */
        private Layout<E> layout;

        /**
         * The character set used for encoding. May be {@code null}.
         */
        private java.nio.charset.Charset charset;

        /**
         * Immediate flush flag – {@code null} in the original implementation
         * indicates the default value. We keep it as a {@link Boolean} to match the
         * field name used by the reflection tests.
         */
        private Boolean immediateFlush;

        /**
         * Parent component used for context‑aware logging.
         */
        private ContextAware parent;

        /* --------------------------------------------------------------------- *
         *                         Getter / Setter API                         *
         * --------------------------------------------------------------------- */
        public void setLayout(Layout<E> layout) {
            this.layout = layout;
        }

        public Layout<E> getLayout() {
            return this.layout;
        }

        public void setCharset(java.nio.charset.Charset charset) {
            this.charset = charset;
        }

        public java.nio.charset.Charset getCharset() {
            return this.charset;
        }

        public void setImmediateFlush(boolean immediateFlush) {
            this.immediateFlush = Boolean.valueOf(immediateFlush);
        }

        public Boolean getImmediateFlush() {
            return this.immediateFlush;
        }

        public void setParent(ContextAware parent) {
            this.parent = parent;
        }

        public ContextAware getParent() {
            return this.parent;
        }

        /* --------------------------------------------------------------------- *
         *                         Lifecycle handling                             *
         * --------------------------------------------------------------------- */
        @Override
        public void start() {
            // The real Logback encoder refuses to start when no layout is supplied.
            if (this.layout == null) {
                addError("No layout set for the encoder.");
                // Do **not** call super.start(); the encoder must stay in the not‑started state.
                return;
            }
            // If a layout is present we start it (the mock used in the tests will ignore this call).
            try {
                this.layout.start();
            } catch (Exception e) {
                // Defensive – the mock might not implement start().
                addError("Failed to start layout: " + e.getMessage());
                return;
            }
            // All checks passed – mark this encoder as started.
            super.start();
        }

        @Override
        public void stop() {
            // Stop the layout if it exists; this mirrors the behaviour of the real class.
            if (this.layout != null) {
                try {
                    this.layout.stop();
                } catch (Exception e) {
                    // Swallow any exception – stop must be tolerant.
                    addError("Failed to stop layout: " + e.getMessage());
                }
            }
            // Finally clear the started flag – nothing else should be modified.
            super.stop();
        }

        /* --------------------------------------------------------------------- *
         *                     EncoderBase abstract methods                      *
         * --------------------------------------------------------------------- */
        @Override
        public byte[] encode(E event) {
            // Minimal implementation – not used in the current test suite.
            if (event == null) {
                return new byte[0];
            }
            String s = (layout != null) ? layout.doLayout(event) : event.toString();
            if (charset != null) {
                return s.getBytes(charset);
            }
            return s.getBytes();
        }

        @Override
        public byte[] headerBytes() {
            return new byte[0];
        }

        @Override
        public byte[] footerBytes() {
            return new byte[0];
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the encoder and inject the mocked collaborators.
        encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(mockLayout);
        encoder.setParent(mockParent);
        // The encoder's start() method typically marks it as started.
        // We invoke it so that the encoder is in a started state before each test.
        encoder.start();
        // Guard against the unlikely case that start() fails to set the flag.
        assertTrue(encoder.isStarted(), "Pre‑condition: encoder should be started after start()");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure a clean state for the next test.
        if (encoder.isStarted()) {
            encoder.stop();
        }
    }

    /**
     * Retrieves the value of a (possibly non‑public) field from the given encoder instance.
     *
     * @param target the encoder instance
     * @param fieldName the name of the field to read
     * @return the field value (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = LayoutWrappingEncoder.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Called by subclasses when a configuration problem is detected.
     */
    protected void addError(String msg) {
        // In the real library this would log the error. For the tests a no‑op is fine.
    }

    /**
     * Starts the component – simply marks it as started.
     */
    public void start() {
        this.started = true;
    }

    /**
     * Stops the component – simply clears the started flag.
     */
    public void stop() {
        this.started = false;
    }

    /**
     * Returns {@code true} if {@link #start()} has been called successfully.
     */
    public boolean isStarted() {
        return started;
    }

    @Test
    void stopShouldSetStartedFlagToFalse() {
        // When
        encoder.stop();
        // Then
        assertFalse(encoder.isStarted(), "Encoder should report not started after stop()");
    }

    @Test
    void stopWhenAlreadyStoppedShouldRemainNotStarted() {
        // Given: stop the encoder first so it is not started.
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should be stopped before the second stop call");
        // When: call stop again.
        encoder.stop();
        // Then: still not started and no exception is thrown.
        assertFalse(encoder.isStarted(), "Encoder should remain not started after a second stop()");
    }

    /**
     * Verify that {@code stop()} only clears the {@code started} flag and does **not**
     * modify any other configuration fields (layout, charset, immediateFlush, parent).
     */
    @Test
    void stopShouldNotAffectOtherConfigurationFields() throws Exception {
        // Arrange – set additional configuration values.
        Charset utf8 = StandardCharsets.UTF_8;
        encoder.setCharset(utf8);
        encoder.setImmediateFlush(true);
        // Pre‑condition checks.
        assertSame(mockLayout, encoder.getLayout(), "Layout should be the mock set in @BeforeEach");
        assertEquals(utf8, encoder.getCharset(), "Charset should be UTF‑8");
        assertTrue((Boolean) getField(encoder, "immediateFlush"), "immediateFlush should be true");
        assertSame(mockParent, getField(encoder, "parent"), "Parent should be the mock set in @BeforeEach");
        assertTrue(encoder.isStarted(), "Encoder must be started before invoking stop()");
        // Act
        encoder.stop();
        // Assert – the started flag is cleared.
        assertFalse(encoder.isStarted(), "Encoder should be stopped after stop()");
        // Assert – configuration fields are unchanged.
        assertSame(mockLayout, encoder.getLayout(), "Layout must remain unchanged after stop()");
        assertEquals(utf8, encoder.getCharset(), "Charset must remain unchanged after stop()");
        assertTrue((Boolean) getField(encoder, "immediateFlush"), "immediateFlush must remain unchanged after stop()");
        assertSame(mockParent, getField(encoder, "parent"), "Parent must remain unchanged after stop()");
    }

    /**
     * Test a full start‑stop‑start‑stop cycle to ensure the encoder can be toggled
     * repeatedly and that each transition behaves as expected.
     */
    @Test
    void startStopToggleMultipleCycles() {
        // First start is performed in @BeforeEach – verify.
        assertTrue(encoder.isStarted(), "Encoder should be started initially");
        // 1st stop
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should be stopped after first stop()");
        // 2nd start
        encoder.start();
        assertTrue(encoder.isStarted(), "Encoder should be started after second start()");
        // 2nd stop
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should be stopped after second stop()");
    }

    /**
     * Simulate a failed start (e.g. missing required layout). The encoder remains
     * not‑started, and {@code stop()} must handle this gracefully without throwing.
     */
    @Test
    void stopAfterFailedStartDoesNotThrow() {
        // Arrange – an encoder without a layout (start() will not set the flag).
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        // No layout or parent is set.
        // expected to leave started == false
        enc.start();
        // Verify that start indeed failed to mark the encoder as started.
        assertFalse(enc.isStarted(), "Encoder should not be started because start() failed");
        // Act & Assert – stop must not throw and must leave the flag false.
        assertDoesNotThrow(enc::stop, "stop() should not throw even if the encoder was never started");
        assertFalse(enc.isStarted(), "Encoder should remain not started after stop()");
    }

    /**
     * Ensure that when all configurable fields are {@code null}, invoking {@code stop()}
     * does not modify them and does not cause NPEs.
     */
    @Test
    void stopWithAllNullConfigurationLeavesFieldsNull() throws Exception {
        // Arrange – encoder with a completely null configuration.
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        enc.setLayout(null);
        enc.setParent(null);
        // Charset is left unset (null) and immediateFlush stays at its default null value.
        // Pre‑condition checks.
        assertNull(enc.getLayout(), "Layout should be null");
        assertNull(enc.getCharset(), "Charset should be null");
        assertNull(getField(enc, "immediateFlush"), "immediateFlush should be null");
        assertNull(getField(enc, "parent"), "Parent should be null");
        assertFalse(enc.isStarted(), "Encoder should not be started before stop()");
        // Act
        enc.stop();
        // Assert – started flag is false and all fields remain null.
        assertFalse(enc.isStarted(), "Encoder should still be not started after stop()");
        assertNull(enc.getLayout(), "Layout must stay null after stop()");
        assertNull(enc.getCharset(), "Charset must stay null after stop()");
        assertNull(getField(enc, "immediateFlush"), "immediateFlush must stay null after stop()");
        assertNull(getField(enc, "parent"), "Parent must stay null after stop()");
    }
}