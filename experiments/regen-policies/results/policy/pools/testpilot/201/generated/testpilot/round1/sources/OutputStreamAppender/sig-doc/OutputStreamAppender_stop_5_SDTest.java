package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;

import static org.junit.Assert.*;

public class OutputStreamAppender_stop_5_SDTest {

    @Test
    public void testStop() throws Exception {
        // Create the appender for a generic DeferredProcessingAware event
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();

        // Mock the underlying OutputStream so we can verify that close() is invoked
        OutputStream mockOutputStream = Mockito.mock(OutputStream.class);
        appender.setOutputStream(mockOutputStream);

        // Mock an Encoder – the appender requires a non‑null encoder to start
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);
        appender.setEncoder(mockEncoder);

        // Start the appender (this will also start the mock encoder)
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Invoke stop() – this should close the stream and mark the appender as stopped
        appender.stop();

        // Verify that the underlying stream was closed exactly once
        Mockito.verify(mockOutputStream, Mockito.times(1)).close();

        // The appender must report that it is no longer started
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }
}
