package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link OutputStreamAppender#setEncoder(Encoder)}.
 */
public class OutputStreamAppender_setEncoder_14_STest {

    @Test
    public void testSetEncoder() {
        // Create the appender under test
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();

        // Mock a Context and assign it to the appender
        Context mockContext = Mockito.mock(Context.class);
        appender.setContext(mockContext);

        // Mock an Encoder
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);

        // Set the encoder and verify behaviour
        appender.setEncoder(mockEncoder);
        assertSame("Encoder should be stored and returned by getEncoder()", mockEncoder, appender.getEncoder());
        Mockito.verify(mockEncoder, Mockito.times(1)).setContext(mockContext);

        // Setting a null encoder should clear the reference and not trigger further interactions
        appender.setEncoder(null);
        assertNull("Encoder should be cleared when set to null", appender.getEncoder());

        // No additional interactions with the mock encoder beyond the verified setContext call
        Mockito.verifyNoMoreInteractions(mockEncoder);
    }
}
