package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import static org.junit.Assert.*;

public class OutputStreamAppender_getOutputStream_1_SBDTest {

    @Test
    public void testGetOutputStream() {
        // Create the appender instance (type parameter can be any DeferredProcessingAware)
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();

        // Initially the output stream should be null
        assertNull("OutputStream should be null before it is set", appender.getOutputStream());

        // Prepare a concrete OutputStream and assign it to the appender
        OutputStream expected = new ByteArrayOutputStream();
        appender.setOutputStream(expected);

        // Verify that getOutputStream returns the same instance that was set
        OutputStream actual = appender.getOutputStream();
        assertSame("OutputStream returned by getOutputStream() should be the one that was set",
                expected, actual);
    }
}
