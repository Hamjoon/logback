package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;

import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_setOutputStream_8_SBDTest {

    @Test
    public void testSetOutputStream() throws Exception {
        // Mock an Encoder – we only care that its start() method is invoked.
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = mock(Encoder.class);

        // Create a minimal concrete OutputStreamAppender.
        OutputStreamAppender<Object> appender = new OutputStreamAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op – not needed for this test.
            }
        };
        appender.setEncoder(mockEncoder);

        // First OutputStream – set it *before* starting the appender.
        OutputStream firstStream = mock(OutputStream.class);
        appender.setOutputStream(firstStream);

        // Start the appender (it is now in the started state).
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // Encoder should have been started once (by appender.start()) and the stream stored.
        verify(mockEncoder, times(1)).start();
        assertSame("First stream should be stored", firstStream, appender.getOutputStream());

        // Second OutputStream – the previous stream must be closed and encoder re‑started.
        OutputStream secondStream = mock(OutputStream.class);
        appender.setOutputStream(secondStream);

        // Verify that the first stream was closed.
        verify(firstStream, times(1)).close();

        // Encoder should have been started a second time.
        verify(mockEncoder, times(2)).start();

        // The appender must now hold the second stream.
        assertSame("Second stream should replace the first", secondStream, appender.getOutputStream());

        // Stop the appender – it must close the current stream.
        appender.stop();
        verify(secondStream, times(1)).close();
    }
}
