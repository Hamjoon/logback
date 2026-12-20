package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OutputStreamAppender#setEncoder(Encoder)}.
 */
public class OutputStreamAppender_setEncoder_14_SBTest {

    @Test
    public void testSetEncoder() {
        // Create an appender instance for a concrete type (String)
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();

        // Initially the encoder should be null
        assertNull("Encoder should be null before setEncoder()", appender.getEncoder());

        // Create a mock encoder
        @SuppressWarnings("unchecked")
        Encoder<String> mockEncoder = (Encoder<String>) Mockito.mock(Encoder.class);

        // Set the encoder
        appender.setEncoder(mockEncoder);

        // Verify that the encoder was stored correctly
        assertSame("Encoder should be the same instance that was set", mockEncoder, appender.getEncoder());

        // Setting a different encoder should replace the previous one
        @SuppressWarnings("unchecked")
        Encoder<String> anotherMock = (Encoder<String>) Mockito.mock(Encoder.class);
        appender.setEncoder(anotherMock);
        assertSame("Encoder should be replaced by the new instance", anotherMock, appender.getEncoder());

        // Setting null should clear the encoder
        appender.setEncoder(null);
        assertNull("Encoder should be null after setting null", appender.getEncoder());
    }
}
