package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertSame;

/**
 * Test for {@link OutputStreamAppender#setEncoder(Encoder)}.
 */
public class OutputStreamAppender_setEncoder_15_STest {

    @Test
    public void testSetEncoder() {
        // Create the appender instance
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();

        // Mock a Context and set it on the appender
        Context mockContext = Mockito.mock(Context.class);
        appender.setContext(mockContext);

        // Mock an Encoder (generic type must be compatible with the appender)
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);

        // Invoke the method under test
        appender.setEncoder(mockEncoder);

        // Verify that the encoder was stored inside the appender
        assertSame("Encoder should be stored in the appender", mockEncoder, appender.getEncoder());

        // The encoder's context is set when the appender is started.
        appender.start();

        // Verify that the encoder received the same context as the appender
        Mockito.verify(mockEncoder).setContext(mockContext);
    }
}
