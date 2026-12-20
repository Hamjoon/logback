package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;

/**
 * Tests for {@link OutputStreamAppender#getEncoder()}.
 */
public class OutputStreamAppender_getEncoder_13_SBTest {

    @Test
    public void testGetEncoder() {
        // Create a concrete instance of the abstract OutputStreamAppender
        OutputStreamAppender<String> appender = new OutputStreamAppender<String>() {
            @Override
            protected OutputStream getOutputStream() {
                // Use an in‑memory stream – the actual content is irrelevant for this test
                return new ByteArrayOutputStream();
            }
        };

        // Initially the encoder should be null
        assertNull("Encoder should be null before being set", appender.getEncoder());

        // Create a mock Encoder and set it on the appender
        @SuppressWarnings("unchecked")
        Encoder<String> mockEncoder = Mockito.mock(Encoder.class);
        appender.setEncoder(mockEncoder);

        // Verify that getEncoder returns the same instance that was set
        assertSame("getEncoder should return the encoder that was set", mockEncoder, appender.getEncoder());
    }
}
