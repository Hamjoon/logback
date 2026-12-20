package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OutputStreamAppender#getEncoder()}.
 */
public class OutputStreamAppender_getEncoder_13_STest {

    @Test
    public void testGetEncoder() {
        // Create an appender instance (generic type can be any DeferredProcessingAware)
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();

        // Initially the encoder should be null
        assertNull("Encoder should be null before it is set", appender.getEncoder());

        // Create a mock encoder
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);

        // Set the mock encoder on the appender
        appender.setEncoder(mockEncoder);

        // After setting, getEncoder should return the same instance
        assertSame("getEncoder should return the encoder that was set", mockEncoder, appender.getEncoder());
    }
}
