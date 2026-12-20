package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link OutputStreamAppender#setEncoder(Encoder)}.
 *
 * The behaviour of {@code setEncoder} depends on the Logback version:
 * in newer versions the encoder is immediately given the appender's context
 * and started, while in older versions this only happens when the appender
 * is started.  To make the test robust across versions we explicitly start
 * the appender after setting the encoder and then verify the expected
 * interactions.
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

        // Set the encoder
        appender.setEncoder(mockEncoder);

        // In some Logback releases the encoder is not given the context until the
        // appender is started, so we start it explicitly to trigger that behaviour.
        appender.start();

        // Verify that the encoder was stored
        assertSame("Encoder should be stored and returned by getEncoder()", mockEncoder, appender.getEncoder());

        // Verify that the encoder received the context and was started
        Mockito.verify(mockEncoder, Mockito.times(1)).setContext(mockContext);
        Mockito.verify(mockEncoder, Mockito.times(1)).start();

        // Setting a null encoder should clear the reference and not trigger further interactions
        appender.setEncoder(null);
        assertNull("Encoder should be cleared when set to null", appender.getEncoder());

        // No additional interactions with the mock encoder beyond the verified calls
        Mockito.verifyNoMoreInteractions(mockEncoder);
    }
}
