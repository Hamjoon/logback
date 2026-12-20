package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

/**
 * Tests for {@link OutputStreamAppender#getOutputStream()}.
 */
public class OutputStreamAppender_getOutputStream_1_SDTest {

    @Test
    public void testGetOutputStream() {
        // Create an appender instance (generic type can be any Object)
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();

        // Initially the output stream should be null
        assertNull("OutputStream should be null before it is set", appender.getOutputStream());

        // Set a concrete OutputStream
        OutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);

        // The getter must return the same instance that was set
        assertSame("OutputStream returned by getOutputStream() must be the one that was set",
                baos, appender.getOutputStream());
    }
}
