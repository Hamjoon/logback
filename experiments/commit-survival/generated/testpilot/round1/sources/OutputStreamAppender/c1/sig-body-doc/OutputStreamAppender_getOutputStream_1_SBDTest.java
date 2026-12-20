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
        // Create a concrete instance of the generic abstract class using an anonymous subclass
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<DeferredProcessingAware>() {
            // No additional behaviour needed for this test
        };

        // Initially the output stream should be null
        assertNull("OutputStream should be null before it is set", appender.getOutputStream());

        // Prepare a concrete OutputStream implementation
        OutputStream baos = new ByteArrayOutputStream();

        // Set the output stream on the appender
        appender.setOutputStream(baos);

        // Verify that getOutputStream returns the same instance that was set
        assertSame("getOutputStream should return the stream that was set via setOutputStream",
                baos, appender.getOutputStream());
    }
}
