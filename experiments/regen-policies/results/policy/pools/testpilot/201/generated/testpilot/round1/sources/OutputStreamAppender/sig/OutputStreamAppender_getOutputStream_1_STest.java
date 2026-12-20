package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

/**
 * Tests for {@link OutputStreamAppender#getOutputStream()}.
 */
public class OutputStreamAppender_getOutputStream_1_STest {

    @Test
    public void testGetOutputStream() {
        // Create an appender for a generic DeferredProcessingAware event type.
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();

        // Initially the output stream should be null.
        assertNull("OutputStream should be null before it is set", appender.getOutputStream());

        // Set a concrete OutputStream and verify that getOutputStream returns the same instance.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);

        OutputStream returned = appender.getOutputStream();
        assertNotNull("OutputStream should not be null after being set", returned);
        assertSame("getOutputStream should return the exact instance that was set", baos, returned);
    }
}
