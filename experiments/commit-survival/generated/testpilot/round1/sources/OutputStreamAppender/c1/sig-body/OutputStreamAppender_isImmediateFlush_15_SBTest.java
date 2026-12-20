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

    /**
     * Simple concrete implementation of {@link OutputStreamAppender} that supplies a
     * {@link ByteArrayOutputStream}. This allows us to instantiate the abstract class
     * without involving any of Logback's internal configuration machinery.
     */
    private static class DummyAppender extends OutputStreamAppender<Object> {
        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();

        @Override
        protected OutputStream getOutputStream() {
            return baos;
        }
    }

    @Test
    public void testIsImmediateFlush() {
        DummyAppender appender = new DummyAppender();

        // By default Logback sets immediateFlush to true.
        assertTrue("Default immediateFlush should be true", appender.isImmediateFlush());

        // Change to false and verify.
        appender.setImmediateFlush(false);
        assertFalse("immediateFlush should be false after setter", appender.isImmediateFlush());

        // Change back to true and verify again.
        appender.setImmediateFlush(true);
        assertTrue("immediateFlush should be true after resetting", appender.isImmediateFlush());
    }
}
