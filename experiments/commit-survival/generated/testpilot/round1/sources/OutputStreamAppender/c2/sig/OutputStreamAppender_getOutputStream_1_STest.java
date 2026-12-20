package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;

/**
 * Tests for {@link OutputStreamAppender#getOutputStream()}.
 */
public class OutputStreamAppender_getOutputStream_1_STest {

    @Test
    public void testGetOutputStream() {
        // Prepare a concrete instance of the abstract OutputStreamAppender
        OutputStreamAppender<Object> appender = new OutputStreamAppender<Object>() {
            @Override
            protected void subAppend(Object eventObject) {
                // No‑op for testing
            }
        };

        // Initially the output stream should be null
        assertNull("OutputStream should be null before it is set", appender.getOutputStream());

        // Set a known OutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);

        // Verify that getOutputStream returns the same instance that was set
        assertSame("getOutputStream should return the stream that was set", baos, appender.getOutputStream());

        // Starting the appender must not change the reference
        appender.start();
        assertSame("OutputStream must remain the same after start()", baos, appender.getOutputStream());

        // Clean up
        appender.stop();
    }
}
