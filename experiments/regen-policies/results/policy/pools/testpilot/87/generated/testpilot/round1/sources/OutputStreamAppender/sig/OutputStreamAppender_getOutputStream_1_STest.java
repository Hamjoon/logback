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
        // Create a concrete instance of the abstract OutputStreamAppender
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<DeferredProcessingAware>() {
        };

        // Initially no output stream has been set
        assertNull("OutputStream should be null before it is set", appender.getOutputStream());

        // Provide a dummy OutputStream
        OutputStream dummyStream = new ByteArrayOutputStream();
        appender.setOutputStream(dummyStream);

        // The getter must return the exact same instance that was set
        assertSame("getOutputStream should return the stream that was set via setOutputStream",
                dummyStream, appender.getOutputStream());

        // Starting the appender must not replace the already‑provided stream
        appender.start();
        assertSame("OutputStream must remain the same after start()", dummyStream, appender.getOutputStream());

        // Clean up
        appender.stop();
    }
}
