package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.OutputStream;

/**
 * Tests for {@link OutputStreamAppender#getOutputStream()}.
 */
public class OutputStreamAppender_getOutputStream_1_SBDTest {

    @Test
    public void testGetOutputStream() {
        // Create an appender instance for a generic DeferredProcessingAware event
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();

        // By default the output stream should be null
        assertNull("OutputStream should be null before it is set", appender.getOutputStream());

        // Create a mock OutputStream and assign it to the appender
        OutputStream mockStream = Mockito.mock(OutputStream.class);
        appender.setOutputStream(mockStream);

        // The getter must return the exact same instance that was set
        assertSame("OutputStream getter should return the stream that was set", mockStream, appender.getOutputStream());
    }
}
