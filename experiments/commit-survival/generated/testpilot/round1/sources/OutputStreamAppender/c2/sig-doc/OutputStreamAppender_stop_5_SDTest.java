package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import java.io.OutputStream;
import java.io.IOException;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_stop_5_SDTest {

    @Test
    public void testStop() throws IOException {
        // Create the appender for a generic DeferredProcessingAware event
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();

        // Mock the underlying OutputStream and Encoder
        OutputStream mockOs = mock(OutputStream.class);
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = (Encoder<DeferredProcessingAware>) mock(Encoder.class);

        // Stub encoder lifecycle methods to do nothing
        doNothing().when(mockEncoder).start();
        doNothing().when(mockEncoder).stop();

        // Configure the appender
        appender.setOutputStream(mockOs);
        appender.setEncoder(mockEncoder);

        // Start the appender – this should invoke encoder.start()
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Now stop the appender
        appender.stop();

        // Verify that the OutputStream was closed exactly once
        verify(mockOs, times(1)).close();

        // Verify that the encoder was stopped exactly once
        verify(mockEncoder, times(1)).stop();

        // The appender must report that it is no longer started
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }
}
