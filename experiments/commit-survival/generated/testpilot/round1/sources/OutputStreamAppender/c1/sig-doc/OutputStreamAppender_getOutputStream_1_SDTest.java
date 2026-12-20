package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import static org.junit.Assert.*;

public class OutputStreamAppender_getOutputStream_1_SDTest {

    @Test
    public void testGetOutputStream() {
        // Create a concrete instance of the abstract OutputStreamAppender
        OutputStreamAppender<Object> appender = new OutputStreamAppender<Object>() {
            @Override
            public void start() {
                // no‑op for this test
            }

            @Override
            public void stop() {
                // no‑op for this test
            }
        };

        // Initially the output stream should be null
        assertNull("OutputStream should be null before it is set", appender.getOutputStream());

        // Set a known OutputStream and verify that getOutputStream returns the same instance
        OutputStream expected = new ByteArrayOutputStream();
        appender.setOutputStream(expected);
        OutputStream actual = appender.getOutputStream();

        assertSame("getOutputStream should return the stream that was set via setOutputStream", expected, actual);
    }
}
