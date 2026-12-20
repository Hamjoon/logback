package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.io.ByteArrayOutputStream;

/**
 * Tests for {@link OutputStreamAppender#setEncoder(Encoder)}.
 */
public class OutputStreamAppender_setEncoder_14_STest {

    @Test
    public void testSetEncoder() {
        // Create a concrete OutputStreamAppender instance (anonymous subclass)
        OutputStreamAppender<String> appender = new OutputStreamAppender<String>() {
            @Override
            protected OutputStream getOutputStream() {
                // Return a dummy stream; it will never be used in this test
                return new ByteArrayOutputStream();
            }
        };

        // Set a known context on the appender
        ContextBase context = new ContextBase();
        appender.setContext(context);

        // Mock an Encoder
        @SuppressWarnings("unchecked")
        Encoder<String> mockEncoder = (Encoder<String>) Mockito.mock(Encoder.class);

        // Invoke the method under test
        appender.setEncoder(mockEncoder);

        // Verify that the encoder was stored inside the appender
        assertSame("Encoder should be stored in the appender", mockEncoder, appender.getEncoder());

        // Verify that the encoder received the same context as the appender
        Mockito.verify(mockEncoder, Mockito.times(1)).setContext(context);

        // Additional sanity: calling setEncoder with null should clear the encoder without NPE
        appender.setEncoder(null);
        assertNull("Encoder should be cleared when set to null", appender.getEncoder());
        // No interaction with a null encoder, so no further verification needed
    }
}
