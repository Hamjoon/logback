package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAware;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.nio.charset.Charset;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_stop_Test {

    // The encoder under test – we use String as the generic type.
    private LayoutWrappingEncoder<String> encoder;

    // but they are part of the class contract and can be injected safely.
    @Mock
    private Layout<String> mockLayout;

    @Mock
    private ContextAware mockParent;

    /**
     * The parent component that provides a {@link ContextAware} context (optional).
     */
    ContextAware parent;

    /**
     * Whether the encoder should flush after each write.  Package‑private as in the original library.
     */
    boolean immediateFlush = true;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder for each test to avoid state leakage.
        encoder = new LayoutWrappingEncoder<>();
        // Inject mocked dependencies (optional, but keeps the object in a realistic state).
        encoder.setLayout(mockLayout);
        encoder.setParent(mockParent);
        encoder.setCharset(Charset.defaultCharset());
        encoder.setImmediateFlush(true);
        encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(mockLayout);
        encoder.setParent(mockParent);
        encoder.setCharset(Charset.defaultCharset());
        encoder.setImmediateFlush(true);
        // Create a fresh encoder for each test to avoid state leakage.
        encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(mockLayout);
        encoder.setParent(mockParent);
        encoder.setCharset(Charset.defaultCharset());
        encoder.setImmediateFlush(true);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the encoder is stopped after each test to release any internal resources.
        if (encoder.isStarted()) {
            encoder.stop();
        }
        if (encoder.isStarted()) {
            encoder.stop();
        }
        // Ensure the encoder is stopped after each test to release any internal resources.
        if (encoder.isStarted()) {
            encoder.stop();
        }
    }

    public ContextAware getParent() {
        return parent;
    }

    public void setParent(ContextAware parent) {
        this.parent = parent;
    }

    public boolean isImmediateFlush() {
        return immediateFlush;
    }

    public void setImmediateFlush(boolean immediateFlush) {
        this.immediateFlush = immediateFlush;
    }

    @Test
    @DisplayName("stop() should set started flag to false after a successful start")
    void stopShouldUnsetStartedFlag() {
        encoder.start();
        assertTrue(encoder.isStarted(), "Precondition: encoder must be started");
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should report not started after stop()");
    }

    @Test
    @DisplayName("stop() on a non‑started encoder leaves started flag false and does not throw")
    void stopOnNonStartedEncoderIsIdempotent() {
        assertFalse(encoder.isStarted(), "Precondition: encoder must not be started");
        // should be harmless
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should remain not started after stop()");
    }

    @Test
    @DisplayName("stop() called multiple times on a never‑started encoder remains idempotent")
    void stopMultipleTimesWhenNeverStarted() {
        assertFalse(encoder.isStarted());
        encoder.stop();
        encoder.stop();
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should stay not started after repeated stop()");
    }

    @Test
    @DisplayName("stop() does not alter layout, charset, immediateFlush or parent")
    void stopDoesNotChangeOtherFields() throws Exception {
        encoder.start();
        assertTrue(encoder.isStarted(), "Encoder must be started before stop");
        Layout<String> layoutBefore = encoder.getLayout();
        Charset charsetBefore = encoder.getCharset();
        // immediateFlush is package‑private in LayoutWrappingEncoder; we access it via reflection.
        Field immediateFlushField = LayoutWrappingEncoder.class.getDeclaredField("immediateFlush");
        immediateFlushField.setAccessible(true);
        Boolean immediateFlushBefore = (Boolean) immediateFlushField.get(encoder);
        // parent is also package‑private; access directly via reflection.
        Field parentField = LayoutWrappingEncoder.class.getDeclaredField("parent");
        parentField.setAccessible(true);
        ContextAware parentBefore = (ContextAware) parentField.get(encoder);
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should be stopped");
        assertSame(layoutBefore, encoder.getLayout(), "Layout reference must stay unchanged");
        assertSame(charsetBefore, encoder.getCharset(), "Charset must stay unchanged");
        assertEquals(immediateFlushBefore, immediateFlushField.get(encoder), "immediateFlush must stay unchanged");
        assertSame(parentBefore, parentField.get(encoder), "Parent reference must stay unchanged");
    }

    @Test
    @DisplayName("stop() after a failed start (no layout) leaves started flag false")
    void stopAfterFailedStartWhenLayoutMissing() {
        LayoutWrappingEncoder<String> encoderNoLayout = new LayoutWrappingEncoder<>();
        encoderNoLayout.setCharset(Charset.defaultCharset());
        encoderNoLayout.setImmediateFlush(true);
        encoderNoLayout.setParent(mockParent);
        // No layout is set – start() should fail.
        encoderNoLayout.start();
        assertFalse(encoderNoLayout.isStarted(), "Encoder start should fail when layout is missing");
        // should be harmless
        encoderNoLayout.stop();
        assertFalse(encoderNoLayout.isStarted(), "Encoder should remain not started after stop()");
    }

    @Test
    @DisplayName("multiple stop() calls after a successful start remain idempotent")
    void multipleStopsAfterSuccessfulStart() {
        encoder.start();
        assertTrue(encoder.isStarted(), "Precondition: encoder must be started");
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should be stopped after first stop()");
        encoder.stop();
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should remain stopped after subsequent stop() calls");
    }

    @Test
    @DisplayName("stop() followed by start() should allow the encoder to be started again")
    void stopThenStartAgain() {
        encoder.start();
        assertTrue(encoder.isStarted(), "Encoder should be started initially");
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should be stopped after stop()");
        encoder.start();
        assertTrue(encoder.isStarted(), "Encoder should be started again after second start()");
    }
}
