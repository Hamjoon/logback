package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

/**
 * Tests for {@link OutputStreamAppender#isImmediateFlush()}.
 */
public class OutputStreamAppender_isImmediateFlush_16_STest {

    @Test
    public void testIsImmediateFlush() {
        // Create a concrete instance of the abstract OutputStreamAppender
        OutputStreamAppender<DeferredProcessingAware> appender =
                new OutputStreamAppender<DeferredProcessingAware>() {
                    @Override
                    public OutputStream getOutputStream() {
                        // Return a harmless in‑memory stream; the actual output is irrelevant for this test
                        return new ByteArrayOutputStream();
                    }
                };

        // By default the appender should flush immediately
        assertTrue("Default immediateFlush should be true", appender.isImmediateFlush());

        // Change the flag to false and verify the getter reflects the change
        appender.setImmediateFlush(false);
        assertFalse("After setImmediateFlush(false) the getter should return false", appender.isImmediateFlush());

        // Set it back to true and verify again
        appender.setImmediateFlush(true);
        assertTrue("After setImmediateFlush(true) the getter should return true", appender.isImmediateFlush());
    }
}
