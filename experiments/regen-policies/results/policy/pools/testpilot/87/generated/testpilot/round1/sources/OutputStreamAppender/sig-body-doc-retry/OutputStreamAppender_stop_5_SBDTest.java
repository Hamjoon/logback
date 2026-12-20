package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.OutputStream;

/**
 * Tests the {@code stop()} method of {@link OutputStreamAppender}.
 */
public class OutputStreamAppender_stop_5_SBDTest {

    /**
     * Verifies that {@code stop()} closes the underlying {@link OutputStream}
     * and marks the appender as not started.
     */
    @Test
    public void testStop() throws Exception { // <-- added throws clause to handle IOException from close()
        // Mock the output stream and encoder
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);

        // Minimal concrete implementation of the abstract class
        class TestAppender extends OutputStreamAppender<DeferredProcessingAware> {
            @Override
            protected void append(DeferredProcessingAware eventObject) {
                // No‑op for this test
            }
        }

        TestAppender appender = new TestAppender();
        appender.setOutputStream(mockOut);
        appender.setEncoder(mockEncoder);

        // Start the appender – this should set the started flag
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Invoke stop()
        appender.stop();

        // Verify that the underlying stream was closed exactly once
        Mockito.verify(mockOut, Mockito.times(1)).close();

        // The appender must no longer be started
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }
}
