package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;

import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_stop_5_STest {

    @Test
    public void testStop() throws Exception {
        // Arrange: create mocks for OutputStream and Encoder
        OutputStream mockOutputStream = mock(OutputStream.class);
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = (Encoder<DeferredProcessingAware>) mock(Encoder.class);

        // Create the appender and inject the mocks
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();
        appender.setOutputStream(mockOutputStream);
        appender.setEncoder(mockEncoder);

        // Start the appender so that it is in the started state
        appender.start();
        assertTrue("Appender should be started before stop()", appender.isStarted());

        // Act: stop the appender
        appender.stop();

        // Assert: verify that the output stream was flushed and closed
        verify(mockOutputStream, times(1)).flush();
        verify(mockOutputStream, times(1)).close();

        // Verify that the encoder was stopped
        verify(mockEncoder, times(1)).stop();

        // The appender should no longer be started
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }
}
