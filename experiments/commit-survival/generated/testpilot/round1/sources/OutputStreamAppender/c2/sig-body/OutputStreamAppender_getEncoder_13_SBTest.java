package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OutputStreamAppender#getEncoder()}.
 */
public class OutputStreamAppender_getEncoder_13_SBTest {

    @Test
    public void testGetEncoder() {
        // Create a concrete instance of the abstract OutputStreamAppender
        OutputStreamAppender<String> appender = new OutputStreamAppender<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op for testing
            }
        };

        // By default the encoder should be null
        assertNull("Encoder should be null before it is set", appender.getEncoder());

        // Create a mock Encoder and set it on the appender
        @SuppressWarnings("unchecked")
        Encoder<String> mockEncoder = Mockito.mock(Encoder.class);
        appender.setEncoder(mockEncoder);

        // getEncoder() must return the same instance that was set
        assertSame("getEncoder() should return the encoder that was set", mockEncoder, appender.getEncoder());
    }
}
