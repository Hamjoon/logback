package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.OutputStream;
import java.io.ByteArrayOutputStream;

/**
 * Tests for {@link OutputStreamAppender#isImmediateFlush()}.
 */
public class OutputStreamAppender_isImmediateFlush_15_SBTest {

    @Test
    public void testIsImmediateFlush() {
        // Create a concrete instance of the abstract OutputStreamAppender
        OutputStreamAppender<Object> appender = new OutputStreamAppender<Object>() {
            @Override
            protected OutputStream getOutputStream() {
                // Use an in‑memory stream – the actual content is irrelevant for this test
                return new ByteArrayOutputStream();
            }
        };

        // By default the flag should be true
        assertTrue("Default immediateFlush should be true", appender.isImmediateFlush());

        // Change the flag to false and verify
        appender.setImmediateFlush(false);
        assertFalse("immediateFlush should be false after setter", appender.isImmediateFlush());

        // Change it back to true and verify again
        appender.setImmediateFlush(true);
        assertTrue("immediateFlush should be true after resetting", appender.isImmediateFlush());
    }
}
