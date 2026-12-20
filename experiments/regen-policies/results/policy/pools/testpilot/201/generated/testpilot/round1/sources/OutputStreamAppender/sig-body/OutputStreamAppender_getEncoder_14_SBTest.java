package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

/**
 * Tests for {@link OutputStreamAppender#getEncoder()}.
 */
public class OutputStreamAppender_getEncoder_14_SBTest {

    @Test
    public void testGetEncoder() {
        // Create a concrete instance of the abstract OutputStreamAppender
        OutputStreamAppender<Object> appender = new OutputStreamAppender<Object>() {
            @Override
            protected OutputStream getOutputStream() {
                // Return a harmless in‑memory stream; the actual output is irrelevant for this test
                return new ByteArrayOutputStream();
            }
        };

        // Initially the encoder should be null
        assertNull("Encoder should be null before being set", appender.getEncoder());

        // Create a mock Encoder and set it on the appender
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = Mockito.mock(Encoder.class);
        appender.setEncoder(mockEncoder);

        // Verify that getEncoder returns the same instance that was set
        Encoder<Object> retrieved = appender.getEncoder();
        assertNotNull("Encoder should not be null after being set", retrieved);
        assertSame("getEncoder should return the exact Encoder instance that was set", mockEncoder, retrieved);
    }
}
