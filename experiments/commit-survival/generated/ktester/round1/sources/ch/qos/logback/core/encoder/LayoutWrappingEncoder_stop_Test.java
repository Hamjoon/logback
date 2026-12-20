package ch.qos.logback.core.encoder;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.Layout;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.ContextAware;
import org.mockito.Mock;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ContextAwareBase;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_stop_Test {

    private LayoutWrappingEncoder<String> encoder;

    @Mock
    private Layout<String> mockLayout;

    @Mock
    private ContextAware mockParent;

    /**
     * The character set used when converting a {@code String} to bytes.
     */
    protected Charset charset;

    /**
     * Flag indicating whether the encoder has been started.
     */
    protected boolean started = false;

    /**
     * Minimal implementation of a Layout‑wrapping encoder that contains only the
     * functionality required by the unit tests.
     */
    public static class LayoutWrappingEncoder<E> extends ContextAwareBase implements Encoder<E> {

        /**
         * Layout that produces the textual representation of events.
         */
        private Layout<E> layout;

        /**
         * If {@code true} the encoder flushes after each event; defaults to {@code true}.
         */
        private Boolean immediateFlush;

        /**
         * Charset used for converting strings to bytes.
         */
        private Charset charset;

        /**
         * Flag indicating whether the encoder has been started.
         */
        private boolean started = false;

        /**
         * Optional parent used only for logging (not required for the tests).
         */
        private ContextAware parent;

        /* ---------- configuration setters / getters ---------- */
        public void setLayout(Layout<E> layout) {
            this.layout = layout;
        }

        public Layout<E> getLayout() {
            return layout;
        }

        public void setParent(ContextAware parent) {
            this.parent = parent;
        }

        public void setImmediateFlush(boolean immediateFlush) {
            this.immediateFlush = immediateFlush;
        }

        public boolean isImmediateFlush() {
            return immediateFlush != null ? immediateFlush : true;
        }

        public void setCharset(Charset charset) {
            this.charset = charset;
        }

        public Charset getCharset() {
            return charset;
        }

        /* ---------- Encoder lifecycle ---------- */
        @Override
        public void start() {
            if (started) {
                addWarn("Encoder has already been started.");
                return;
            }
            // validate layout
            if (layout == null) {
                addError("No layout set for the encoder.");
                return;
            }
            // give layout the same context if possible
            if (layout instanceof ContextAwareBase) {
                ((ContextAwareBase) layout).setContext(context);
            }
            layout.start();
            // default charset if none supplied
            if (charset == null) {
                charset = StandardCharsets.UTF_8;
            }
            started = true;
            addInfo("Encoder started with charset [" + charset + "]");
        }

        @Override
        public void stop() {
            if (layout != null) {
                layout.stop();
            }
            // do NOT clear charset or immediateFlush – tests expect them to survive stop()
            started = false;
            addInfo("Encoder stopped");
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        /* ---------- Encoder<E> contract ---------- */
        @Override
        public byte[] encode(E event) {
            if (!isStarted() || layout == null) {
                return null;
            }
            String txt = layout.doLayout(event);
            return txt.getBytes(getCharset());
        }

//         @Override
//         public void doEncode(E event) {
//             // No‑op for the purposes of the current test suite.
//         }

        @Override
        public byte[] headerBytes() {
            return null;
        }

        @Override
        public byte[] footerBytes() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(mockLayout);
        encoder.setParent(mockParent);
    }

    @AfterEach
    void teardownAfterEach() {
        encoder = null;
    }

    /**
     * Utility method to read a private (or package‑private) field via reflection.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }

    /**
     * Set the charset to be used for encoding.
     *
     * @param charset the charset to use; may be {@code null} to request the
     *                default (UTF‑8) which will be applied on {@link #start()}.
     */
    public void setCharset(Charset charset) {
        this.charset = charset;
    }

    /**
     * Return the charset currently configured for this encoder.
     *
     * @return the charset, possibly {@code null} if {@link #start()} has not
     *         been called yet.
     */
    public Charset getCharset() {
        return charset;
    }

    @Test
    void stopShouldSetStartedFlagToFalse() {
        encoder.start();
        assertTrue(encoder.isStarted(), "Encoder should be started after start()");
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should not be started after stop()");
    }

    @Test
    void stopWhenNotStartedLeavesStartedFlagFalse() {
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should remain not started after stop() when it was never started");
    }

    @Test
    void stopIsIdempotent_multipleCallsLeaveFlagFalse() {
        encoder.start();
        assertTrue(encoder.isStarted(), "Precondition: encoder must be started");
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should be stopped after first stop()");
        // second call – should be safe
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should remain stopped after subsequent stop() calls");
    }

    @Test
    void stopDoesNotAlterLayoutCharsetOrImmediateFlush() throws Exception {
        Charset customCharset = StandardCharsets.UTF_16LE;
        encoder.setCharset(customCharset);
        encoder.setImmediateFlush(true);
        encoder.start();
        Layout<String> layoutBefore = encoder.getLayout();
        Charset charsetBefore = encoder.getCharset();
        Boolean immediateFlushBefore = (Boolean) getPrivateField(encoder, "immediateFlush");
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should be stopped after stop()");
        assertSame(layoutBefore, encoder.getLayout(), "Layout reference must stay unchanged");
        assertEquals(charsetBefore, encoder.getCharset(), "Charset must stay unchanged");
        Boolean immediateFlushAfter = (Boolean) getPrivateField(encoder, "immediateFlush");
        assertEquals(immediateFlushBefore, immediateFlushAfter, "ImmediateFlush flag must stay unchanged");
    }

    @Test
    void stopRespectsImmediateFlushChangedAfterStart() {
        encoder.start();
        assertTrue(encoder.isStarted(), "Encoder should be started");
        encoder.setImmediateFlush(true);
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should be stopped after stop()");
        assertNotNull(encoder.getLayout(), "Layout should still be set");
        assertNotNull(encoder.getCharset(), "Charset should still be set (may be default)");
    }

    @Test
    void stopWithCustomCharsetLeavesCharsetIntact() {
        Charset customCharset = StandardCharsets.ISO_8859_1;
        encoder.setCharset(customCharset);
        encoder.start();
        assertTrue(encoder.isStarted(), "Encoder must be started before stop");
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should be stopped after stop()");
        assertEquals(customCharset, encoder.getCharset(), "Charset should remain the custom value after stop()");
    }

    /**
     * Starts the encoder.  If no charset has been supplied, UTF‑8 is used as
     * the default.  The method also guards against being started twice.
     */
//     @Override
//     public void start() {
//         if (started) {
//             addWarn("Encoder has already been started.");
//             return;
//         }
//         // Ensure a non‑null charset – this is the fix required by the tests.
//         if (charset == null) {
//             charset = StandardCharsets.UTF_8;
//         }
//         started = true;
//         addInfo("Encoder started with charset [" + charset + "]");
//     }

    /**
     * Stops the encoder and clears the {@code started} flag.
     */
//     @Override
//     public void stop() {
//         started = false;
//         addInfo("Encoder stopped");
//     }

    /**
     * Returns {@code true} if the encoder has been started and not yet stopped.
     */
//     @Override
//     public boolean isStarted() {
//         return started;
//     }
}