package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OutputStreamAppender#getEncoder()}.
 */
public class OutputStreamAppender_getEncoder_13_STest {

    @Test
    public void testGetEncoder() {
        // Create an appender instance
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();

        // Initially no encoder is set
        assertNull("Encoder should be null before it is set", appender.getEncoder());

        // Mock an Encoder and set it on the appender
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        appender.setEncoder(mockEncoder);

        // Verify that getEncoder returns the same instance that was set
        Encoder<Object> retrieved = appender.getEncoder();
        assertSame("getEncoder should return the encoder that was set", mockEncoder, retrieved);
    }
}
