package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OutputStreamAppender#getOutputStream()}.
 */
public class OutputStreamAppender_getOutputStream_1_SDTest {

    @Test
    public void testGetOutputStream() {
        // Create the appender for a generic DeferredProcessingAware event
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();

        // Mock an encoder – the appender requires a non‑null encoder before start()
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);
        appender.setEncoder(mockEncoder);

        // Provide a concrete OutputStream instance
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);

        // Start the appender (initialises internal state)
        appender.start();

        // Verify that getOutputStream() returns the same instance that was set
        OutputStream returned = appender.getOutputStream();
        assertNotNull("OutputStream should not be null after start()", returned);
        assertSame("getOutputStream() must return the stream supplied via setOutputStream()", baos, returned);

        // Clean up
        appender.stop();
    }
}
