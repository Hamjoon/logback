package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.rolling.LengthCounter;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test class for {@link OutputStreamAppender#getEncoder()}.
 */
public class OutputStreamAppender_getEncoder_14_STest {

    @Test
    public void testGetEncoder() {
        // Create an OutputStreamAppender instance for a generic type that implements DeferredProcessingAware
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();

        // Initially the encoder should be null
        assertNull("Encoder should be null before it is set", appender.getEncoder());

        // Create a mock Encoder
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);

        // Set the mock encoder on the appender
        appender.setEncoder(mockEncoder);

        // After setting, getEncoder should return the same instance
        assertSame("getEncoder should return the encoder that was set", mockEncoder, appender.getEncoder());

        // Verify that the encoder has not been started automatically (OutputStreamAppender does not start it in setEncoder)
        // This is just an additional sanity check; the main purpose is to verify the getter behavior.
        Mockito.verify(mockEncoder, Mockito.never()).start();
    }
}
