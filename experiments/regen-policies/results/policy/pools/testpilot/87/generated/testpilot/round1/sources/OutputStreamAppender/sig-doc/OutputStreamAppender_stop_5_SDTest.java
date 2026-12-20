package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import java.io.IOException;
import java.io.OutputStream;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@link OutputStreamAppender#stop()} method.
 */
public class OutputStreamAppender_stop_5_SDTest {

    /**
     * Verifies that {@code stop()} closes the underlying {@link OutputStream}
     * and marks the appender as not started.
     */
    @Test
    public void testStop() throws IOException {
        // Mock the output stream and encoder
        OutputStream mockStream = mock(OutputStream.class);
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = mock(Encoder.class);

        // Encoder is considered started already
        when(mockEncoder.isStarted()).thenReturn(true);

        // Create a concrete appender that returns the mocked stream
        class TestOutputStreamAppender extends OutputStreamAppender<Object> {
            private final OutputStream os;
            TestOutputStreamAppender(OutputStream os) { this.os = os; }
            @Override
            protected OutputStream getOutputStream() throws IOException {
                return os;
            }
        }

        TestOutputStreamAppender appender = new TestOutputStreamAppender(mockStream);
        appender.setEncoder(mockEncoder);
        appender.setName("TEST");

        // Start the appender – this should succeed and set the started flag
        assertTrue("Appender should start successfully", appender.start());
        assertTrue("Appender must be started after start()", appender.isStarted());

        // Invoke stop()
        appender.stop();

        // Verify that the underlying stream was closed exactly once
        verify(mockStream, times(1)).close();

        // The appender must no longer be started
        assertFalse("Appender must not be started after stop()", appender.isStarted());
    }
}
