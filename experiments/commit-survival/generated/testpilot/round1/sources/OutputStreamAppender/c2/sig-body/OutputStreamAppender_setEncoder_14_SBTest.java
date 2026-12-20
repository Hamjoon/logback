package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertNull;

/**
 * Tests for {@link OutputStreamAppender#setEncoder(Encoder)}.
 */
public class OutputStreamAppender_setEncoder_14_SBTest {

    @Test
    public void testSetEncoder() {
        // Create an appender instance (type parameter is irrelevant for this test)
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();

        // Initially the encoder should be null
        assertNull("Encoder should be null before being set", appender.getEncoder());

        // Create a mock Encoder
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = Mockito.mock(Encoder.class);

        // Set the encoder
        appender.setEncoder(mockEncoder);

        // Verify that the encoder was stored correctly
        assertSame("Encoder set via setEncoder should be returned by getEncoder", mockEncoder, appender.getEncoder());

        // Reset to null and verify again
        appender.setEncoder(null);
        assertNull("Encoder should be null after setting to null", appender.getEncoder());
    }
}
