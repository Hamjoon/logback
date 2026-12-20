package ch.qos.logback.core.encoder;

import ch.qos.logback.core.OutputStreamAppender;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.ContextAware;
// added matcher import
import static org.mockito.ArgumentMatchers.contains;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_start_Test {

    // The encoder under test – created fresh for each test method
    private LayoutWrappingEncoder<Object> encoder;

    // a concrete immediateFlush value used in the tests
    private static final boolean IMMEDIATE_FLUSH = true;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new encoder instance before each test
        encoder = new LayoutWrappingEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the encoder is stopped after each test to avoid side‑effects
        if (encoder.isStarted()) {
            encoder.stop();
        }
    }

    /**
     * When {@code immediateFlush} is {@code null} the encoder should simply
     * become started without interacting with the parent appender.
     */
    @Test
    void startWhenImmediateFlushIsNull_ShouldOnlyMarkStarted() {
        // given – a dummy parent (irrelevant because immediateFlush == null)
        ContextAware dummyParent = mock(ContextAware.class);
        encoder.setParent(dummyParent);
        // when
        encoder.start();
        // then
        assertTrue(encoder.isStarted(), "Encoder should be marked as started");
        // No interaction with the parent should have happened.
        verifyNoInteractions(dummyParent);
    }

    /**
     * When {@code immediateFlush} is set and the parent is an {@link OutputStreamAppender},
     * the encoder must forward the flag to the parent and log a warning.
     */
    @Test
    void startWithImmediateFlushAndParentIsOutputStreamAppender_ShouldSetParentFlagAndWarn() {
        // given – mock OutputStreamAppender and configure the encoder
        @SuppressWarnings("unchecked")
        OutputStreamAppender<Object> mockAppender = mock(OutputStreamAppender.class);
        encoder.setParent(mockAppender);
        encoder.setImmediateFlush(IMMEDIATE_FLUSH);
        // Spy the encoder to capture protected addWarn calls
        LayoutWrappingEncoder<Object> spyEncoder = spy(encoder);
        // when
        spyEncoder.start();
        // then – encoder is started
        assertTrue(spyEncoder.isStarted(), "Encoder should be marked as started");
        // the flag is propagated to the parent
        verify(mockAppender, times(1)).setImmediateFlush(IMMEDIATE_FLUSH);
        // a warning containing the expected text is logged
        verify(spyEncoder, times(1)).addWarn(contains("Setting the \"immediateFlush\" property of the enclosing appender"));
    }

    /**
     * When {@code immediateFlush} is set but the parent does **not** implement
     * {@link OutputStreamAppender}, the encoder should log an error and still start.
     */
    @Test
    void startWithImmediateFlushAndParentNotOutputStreamAppender_ShouldLogError() {
        // given – a generic ContextAware mock that is NOT an OutputStreamAppender
        ContextAware nonAppenderParent = mock(ContextAware.class);
        encoder.setParent(nonAppenderParent);
        encoder.setImmediateFlush(IMMEDIATE_FLUSH);
        // Spy the encoder to capture protected addError calls
        LayoutWrappingEncoder<Object> spyEncoder = spy(encoder);
        // when
        spyEncoder.start();
        // then – encoder is started
        assertTrue(spyEncoder.isStarted(), "Encoder should be marked as started");
        // No attempt to call setImmediateFlush on a non‑appender
        verifyNoMoreInteractions(nonAppenderParent);
        // An error containing the expected text is logged
        verify(spyEncoder, times(1)).addError(contains("Could not set the \"immediateFlush\" property of the enclosing appender"));
    }
}
