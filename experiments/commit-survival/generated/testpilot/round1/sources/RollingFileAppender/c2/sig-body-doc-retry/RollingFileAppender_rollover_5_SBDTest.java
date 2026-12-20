package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests the {@link RollingFileAppender#rollover()} method.
 * The test verifies that the appender can be started and that a call to
 * {@code rollover()} does not throw and leaves the appender in a started state
 * with the original file name still configured.
 */
public class RollingFileAppender_rollover_5_SBDTest {

    @Test
    public void testRollover() {
        // Create the appender instance.
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Minimal configuration required for the appender to be started.
        // ContextUtil#getContext() is an instance method, so we need an instance.
        ContextUtil contextUtil = new ContextUtil();
        appender.setContext(contextUtil.getContext());
        appender.setFile("target/rollingfileappender-test.log");

        // Start the appender – this also initialises its internal lock.
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // Invoke the method under test. No I/O is performed because the file does not
        // actually exist, but the method must complete without throwing.
        appender.rollover();

        // After rollover the appender should still be started and still reference
        // the same file name (the private attemptOpenFile() would have re‑opened it).
        assertTrue("Appender should remain started after rollover", appender.isStarted());
        assertEquals("target/rollingfileappender-test.log", appender.getFile());
    }
}
