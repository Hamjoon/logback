package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.rolling.LengthCounter;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_updateByteCount_11_SBTest {

    /**
     * A thin subclass that makes the protected {@code updateByteCount(byte[])} method
     * publicly accessible for testing.
     */
    private static class TestableOutputStreamAppender extends OutputStreamAppender<Object> {
        void invokeUpdateByteCount(byte[] bytes) {
            updateByteCount(bytes);
        }
    }

    @Test
    public void testUpdateByteCount() {
        // Arrange – create a mock LengthCounter and a testable appender
        LengthCounter mockCounter = mock(LengthCounter.class);
        TestableOutputStreamAppender appender = new TestableOutputStreamAppender();

        // Inject the mock LengthCounter via the public setter (if available) or reflection.
        // OutputStreamAppender provides a public setter, so we use it.
        appender.setLengthCounter(mockCounter);

        // Act – call the method with a known byte array length
        byte[] firstPayload = new byte[7]; // length = 7
        appender.invokeUpdateByteCount(firstPayload);

        // Assert – the mock LengthCounter should have been incremented by 7
        verify(mockCounter).increment(7L);
        verifyNoMoreInteractions(mockCounter);

        // Reset interactions to test the null‑counter path
        reset(mockCounter);
        appender.setLengthCounter(null); // simulate the case where no LengthCounter is configured

        // Act – call the method again; it should simply return without throwing
        byte[] secondPayload = new byte[3]; // length = 3
        try {
            appender.invokeUpdateByteCount(secondPayload);
        } catch (Exception e) {
            fail("updateByteCount should not throw when lengthCounter is null, but threw: " + e);
        }

        // Verify that no interaction with the mock occurred (it is detached)
        verifyNoInteractions(mockCounter);
    }
}
