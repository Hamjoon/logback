package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

public class OutputStreamAppender_setEncoder_14_SBTest {

    @Test
    public void testSetEncoder() throws Exception {
        // Create an appender for a concrete event type (String)
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();

        // Verify initial state: encoder field should be null
        Field encoderField = OutputStreamAppender.class.getDeclaredField("encoder");
        encoderField.setAccessible(true);
        assertNull("Encoder should be null before setEncoder()", encoderField.get(appender));

        // Mock an Encoder and set it
        @SuppressWarnings("unchecked")
        Encoder<String> mockEncoder = (Encoder<String>) Mockito.mock(Encoder.class);
        appender.setEncoder(mockEncoder);

        // Verify that the internal encoder field now references the mock
        Object storedEncoder = encoderField.get(appender);
        assertSame("Encoder field should reference the encoder passed to setEncoder()", mockEncoder, storedEncoder);

        // Set encoder to null and verify the field is cleared
        appender.setEncoder(null);
        assertNull("Encoder should be null after setting null", encoderField.get(appender));
    }
}
