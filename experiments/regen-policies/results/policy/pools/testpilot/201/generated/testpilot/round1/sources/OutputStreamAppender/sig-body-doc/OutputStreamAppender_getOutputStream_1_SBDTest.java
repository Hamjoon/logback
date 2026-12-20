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
public class OutputStreamAppender_getOutputStream_1_SBDTest {

    @Test
    public void testGetOutputStream() {
        // Create the appender (raw type is acceptable for the test)
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();

        // Initially the output stream should be null
        assertNull("Output stream should be null before it is set", appender.getOutputStream());

        // Prepare a concrete OutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Set the output stream on the appender
        appender.setOutputStream(baos);

        // The getter must return the exact same instance that was set
        OutputStream returned = appender.getOutputStream();
        assertSame("getOutputStream() should return the stream that was set via setOutputStream()", baos, returned);
    }
}
