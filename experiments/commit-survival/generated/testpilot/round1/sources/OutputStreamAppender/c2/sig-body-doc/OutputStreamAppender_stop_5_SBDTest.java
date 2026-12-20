package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;

import static org.junit.Assert.*;

public class OutputStreamAppender_stop_5_SBDTest {

    @Test
    public void testStop() throws Exception {
        // Mock the underlying OutputStream
        OutputStream mockOut = Mockito.mock(OutputStream.class);

        // Mock an Encoder – the appender only checks that it is started
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = Mockito.mock(Encoder.class);
        Mockito.when(mockEncoder.isStarted()).thenReturn(true);
        // encode() is never called in this test, but we stub it anyway
        Mockito.when(mockEncoder.encode(Mockito.any())).thenReturn(new byte[0]);

        // Create the appender and wire the mocks
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(mockOut);

        // Start the appender – it should become started
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Invoke stop() – the output stream must be closed and the appender stopped
        appender.stop();

        // Verify that close() was called exactly once on the mock OutputStream
        Mockito.verify(mockOut, Mockito.times(1)).close();

        // The appender must now report that it is not started
        assertFalse("Appender should be stopped after stop()", appender.isStarted());

        // A second call to stop() must be a no‑op (no additional close)
        appender.stop();
        Mockito.verify(mockOut, Mockito.times(1)).close(); // still only one close
    }
}
