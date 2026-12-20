package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

public class OutputStreamAppender_getEncoder_13_SBTest {

    @Test
    public void testGetEncoder() {
        // Create a concrete instance of the abstract OutputStreamAppender
        OutputStreamAppender<String> appender = new OutputStreamAppender<String>() {
            @Override
            public OutputStream getOutputStream() {
                // Return a dummy output stream for the purpose of the test
                return new ByteArrayOutputStream();
            }
        };

        // Initially the encoder should be null
        assertNull("Encoder should be null before it is set", appender.getEncoder());

        // Set a mock encoder and verify that getEncoder returns the same instance
        @SuppressWarnings("unchecked")
        Encoder<String> mockEncoder = Mockito.mock(Encoder.class);
        appender.setEncoder(mockEncoder);
        assertSame("getEncoder should return the encoder that was set", mockEncoder, appender.getEncoder());
    }
}
