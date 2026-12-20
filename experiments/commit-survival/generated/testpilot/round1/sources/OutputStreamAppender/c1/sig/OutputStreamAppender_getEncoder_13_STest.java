package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test class for {@link OutputStreamAppender#getEncoder()}.
 */
public class OutputStreamAppender_getEncoder_13_STest {

    @Test
    public void testGetEncoder() {
        // Create an appender instance with a generic type (Object)
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();

        // 1. By default the encoder should be null
        assertNull("Encoder should be null before it is set", appender.getEncoder());

        // 2. Set a mock encoder and verify that getEncoder returns the same instance
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        appender.setEncoder(mockEncoder);
        assertSame("getEncoder should return the encoder that was set", mockEncoder, appender.getEncoder());

        // 3. Starting the appender must not change the encoder reference
        appender.start();
        assertSame("Encoder reference must remain unchanged after start()", mockEncoder, appender.getEncoder());
    }
}
