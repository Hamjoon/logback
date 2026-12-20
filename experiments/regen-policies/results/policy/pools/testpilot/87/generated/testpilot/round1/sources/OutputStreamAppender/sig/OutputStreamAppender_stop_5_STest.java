package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import java.io.OutputStream;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code stop()} method of {@link OutputStreamAppender}.
 */
public class OutputStreamAppender_stop_5_STest {

    /**
     * Verifies that {@code stop()} flushes and closes the output stream,
     * stops the encoder and marks the appender as not started.
     */
    @Test
    public void testStop() throws Exception {
        // Mock collaborators
        OutputStream mockOs = Mockito.mock(OutputStream.class);
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);

        // Encoder start/stop are no‑ops for the test
        Mockito.doNothing().when(mockEncoder).start();
        Mockito.doNothing().when(mockEncoder).stop();

        // Create a concrete appender that exposes the protected fields
        TestOutputStreamAppender appender = new TestOutputStreamAppender();
        appender.setOutputStream(mockOs);
        appender.setEncoder(mockEncoder);

        // Start the appender – this will invoke encoder.start()
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Invoke the method under test
        appender.stop();

        // Verify that the output stream was flushed and closed
        Mockito.verify(mockOs, Mockito.times(1)).flush();
        Mockito.verify(mockOs, Mockito.times(1)).close();

        // Verify that the encoder was stopped
        Mockito.verify(mockEncoder, Mockito.times(1)).stop();

        // The appender must no longer be started
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }

    /**
     * Simple concrete subclass exposing the protected fields of {@link OutputStreamAppender}
     * so that the test can inject mocks.
     */
    private static class TestOutputStreamAppender extends OutputStreamAppender<Object> {
        void setOutputStream(OutputStream os) {
            this.outputStream = os;
        }

        void setEncoder(Encoder<Object> enc) {
            this.encoder = enc;
        }
    }
}
