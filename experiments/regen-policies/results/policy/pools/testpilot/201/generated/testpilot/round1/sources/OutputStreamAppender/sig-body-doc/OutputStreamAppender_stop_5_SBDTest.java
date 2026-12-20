package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_stop_5_SBDTest {

    /**
     * Verifies that {@link OutputStreamAppender#stop()} closes the underlying
     * {@link OutputStream}, clears the started flag and does not attempt to close
     * the stream again when invoked a second time (i.e. when the appender is not
     * started).
     */
    @Test
    public void testStop() throws IOException {
        // ----- arrange -------------------------------------------------------
        // a mock OutputStream to verify close() invocation
        OutputStream mockOut = mock(OutputStream.class);
        // a mock Encoder – the appender requires a non‑null encoder to start
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = mock(Encoder.class);
        // make encoder.start() a no‑op (it returns void)
        doNothing().when(mockEncoder).start();

        // concrete subclass of the abstract OutputStreamAppender
        TestOutputStreamAppender appender = new TestOutputStreamAppender();
        appender.setName("TEST");
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(mockOut);
        // start the appender – this should set the started flag
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // ----- act -----------------------------------------------------------
        // first stop – should close the stream and clear the started flag
        appender.stop();

        // ----- assert --------------------------------------------------------
        // verify that the underlying stream was closed exactly once
        verify(mockOut, times(1)).close();
        // the appender must no longer be started
        assertFalse("Appender should not be started after stop()", appender.isStarted());

        // second stop – should be a no‑op (stream already closed, no extra close)
        appender.stop();
        // still only one close invocation
        verify(mockOut, times(1)).close();
    }

    /**
     * Minimal concrete implementation of {@link OutputStreamAppender} for testing.
     */
    private static class TestOutputStreamAppender extends OutputStreamAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the stop() behaviour.
        }
    }
}
