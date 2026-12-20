package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_stop_Test {

    // The encoder under test – we use String as the generic type.
    private LayoutWrappingEncoder<String> encoder;

    // but they are part of the class contract and can be injected safely.
    @Mock
    private Layout<String> mockLayout;

    @Mock
    private ContextAware mockParent;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder for each test to avoid state leakage.
        encoder = new LayoutWrappingEncoder<>();
        // Inject mocked dependencies (optional, but keeps the object in a realistic state).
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
    }

    @Test
    @DisplayName("stop() should set started flag to false after a successful start")
    void stopShouldUnsetStartedFlag() {
        // Given: the encoder has been started
        encoder.start();
        assertTrue(encoder.isStarted(), "Precondition: encoder must be started");
        // When: stop() is invoked
        encoder.stop();
        // Then: the started flag must be false
        assertFalse(encoder.isStarted(), "Encoder should report not started after stop()");
    }

    @Test
    @DisplayName("stop() on a non‑started encoder leaves started flag false and does not throw")
    void stopOnNonStartedEncoderIsIdempotent() {
        // Given: encoder has never been started; started flag defaults to false
        assertFalse(encoder.isStarted(), "Precondition: encoder must not be started");
        // When: stop() is called
        // (No exception should be thrown)
        encoder.stop();
        // Then: started flag remains false
        assertFalse(encoder.isStarted(), "Encoder should remain not started after stop()");
    }

    @Test
    @DisplayName("stop() called multiple times on a never‑started encoder remains idempotent")
    void stopMultipleTimesWhenNeverStarted() {
        // Precondition: encoder not started
        assertFalse(encoder.isStarted());
        // Call stop() three times consecutively
        encoder.stop();
        encoder.stop();
        encoder.stop();
        // Verify that the started flag is still false and no exception was thrown
        assertFalse(encoder.isStarted(), "Encoder should stay not started after repeated stop()");
    }

    @Test
    @DisplayName("stop() does not alter layout, charset, immediateFlush or parent")
    void stopDoesNotChangeOtherFields() throws Exception {
        // Arrange: set explicit values (already done in @BeforeEach) and start the encoder
        encoder.start();
        assertTrue(encoder.isStarted(), "Encoder must be started before stop");
        // Capture current field values via getters / reflection
        Layout<String> layoutBefore = encoder.getLayout();
        Charset charsetBefore = encoder.getCharset();
        // immediateFlush is package‑private; access via reflection
        Field immediateFlushField = LayoutWrappingEncoder.class.getDeclaredField("immediateFlush");
        immediateFlushField.setAccessible(true);
        Boolean immediateFlushBefore = (Boolean) immediateFlushField.get(encoder);
        // package‑private access is allowed
        ContextAware parentBefore = encoder.parent;
        // Act: stop the encoder
        encoder.stop();
        // Assert: started flag is false
        assertFalse(encoder.isStarted(), "Encoder should be stopped");
        // Verify that the other fields retained their values
        assertSame(layoutBefore, encoder.getLayout(), "Layout reference must stay unchanged");
        assertSame(charsetBefore, encoder.getCharset(), "Charset must stay unchanged");
        assertEquals(immediateFlushBefore, immediateFlushField.get(encoder), "immediateFlush must stay unchanged");
        assertSame(parentBefore, encoder.parent, "Parent reference must stay unchanged");
    }

    @Test
    @DisplayName("stop() after a failed start (no layout) leaves started flag false")
    void stopAfterFailedStartWhenLayoutMissing() {
        // Arrange: create a fresh encoder without setting a layout
        LayoutWrappingEncoder<String> encoderNoLayout = new LayoutWrappingEncoder<>();
        encoderNoLayout.setCharset(Charset.defaultCharset());
        encoderNoLayout.setImmediateFlush(true);
        encoderNoLayout.setParent(mockParent);
        // Do NOT set layout -> start() should fail (started stays false)
        // Act: attempt to start
        encoderNoLayout.start();
        // Assert: start must have failed
        assertFalse(encoderNoLayout.isStarted(), "Encoder start should fail when layout is missing");
        // Act: call stop() – should be harmless
        encoderNoLayout.stop();
        // Assert: still not started and no exception thrown
        assertFalse(encoderNoLayout.isStarted(), "Encoder should remain not started after stop()");
    }

    @Test
    @DisplayName("multiple stop() calls after a successful start remain idempotent")
    void multipleStopsAfterSuccessfulStart() {
        // Arrange: start encoder successfully
        encoder.start();
        assertTrue(encoder.isStarted(), "Precondition: encoder must be started");
        // Act: call stop() three times
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should be stopped after first stop()");
        encoder.stop();
        encoder.stop();
        // Assert: started flag stays false and no exception occurs
        assertFalse(encoder.isStarted(), "Encoder should remain stopped after subsequent stop() calls");
    }

    @Test
    @DisplayName("stop() followed by start() should allow the encoder to be started again")
    void stopThenStartAgain() {
        // Arrange: start the encoder
        encoder.start();
        assertTrue(encoder.isStarted(), "Encoder should be started initially");
        // Act: stop it
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should be stopped after stop()");
        // Act: start again
        encoder.start();
        // Assert: encoder is started again
        assertTrue(encoder.isStarted(), "Encoder should be started again after second start()");
    }
}
