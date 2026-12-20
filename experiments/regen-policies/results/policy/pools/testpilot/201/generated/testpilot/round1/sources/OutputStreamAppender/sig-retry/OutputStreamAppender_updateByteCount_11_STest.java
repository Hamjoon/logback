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

import java.io.OutputStream;
import java.io.ByteArrayOutputStream;

/**
 * Test for {@link OutputStreamAppender#updateByteCount(byte[])}.
 */
public class OutputStreamAppender_updateByteCount_11_STest {

    /**
     * A concrete subclass that exposes the protected {@code updateByteCount}
     * method for testing purposes.
     */
    private static class TestAppender extends OutputStreamAppender<Object> {

        /** The {@link OutputStreamAppender} declares this method as {@code public},
         *  therefore the overriding method must also be {@code public}. */
        @Override
        public OutputStream getOutputStream() {
            // The actual stream is irrelevant for this test.
            return new ByteArrayOutputStream();
        }

        /** Expose the protected method for the test. */
        public void callUpdateByteCount(byte[] bytes) {
            super.updateByteCount(bytes);
        }
    }

    @Test
    public void testUpdateByteCount() {
        // Arrange
        TestAppender appender = new TestAppender();

        // LengthCounter is abstract – use a Mockito mock.
        LengthCounter counter = Mockito.mock(LengthCounter.class);
        // OutputStreamAppender provides a public setter for the counter.
        appender.setLengthCounter(counter);

        byte[] tenBytes = new byte[10]; // length = 10
        byte[] fiveBytes = new byte[5]; // length = 5

        // Act & Assert

        // 1. Normal case – non‑null array and a present LengthCounter
        appender.callUpdateByteCount(tenBytes);
        Mockito.verify(counter, Mockito.times(1)).increment(10L);

        // 2. Subsequent call adds to the existing count
        appender.callUpdateByteCount(fiveBytes);
        Mockito.verify(counter, Mockito.times(1)).increment(5L);

        // 3. Null byte array must be ignored (no change, no NPE)
        appender.callUpdateByteCount(null);
        // No additional interaction with the counter should have happened.
        Mockito.verifyNoMoreInteractions(counter);

        // 4. When LengthCounter is null the method must silently ignore the array
        appender.setLengthCounter(null);
        // No exception should be thrown here
        appender.callUpdateByteCount(tenBytes);
        // Since the counter is null we cannot verify anything – the test passes if no exception occurs.
    }
}
