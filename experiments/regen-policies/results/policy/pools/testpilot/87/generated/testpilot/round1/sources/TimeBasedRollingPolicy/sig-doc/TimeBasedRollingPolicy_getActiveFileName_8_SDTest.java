package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Tests for {@link TimeBasedRollingPolicy#getActiveFileName()}.
 */
public class TimeBasedRollingPolicy_getActiveFileName_8_SDTest {

    /**
     * Verifies that {@code getActiveFileName()} returns the file name supplied by the
     * parent appender when it is set, and otherwise returns the file name generated
     * from the {@code FileNamePattern}.
     */
    @Test
    public void testGetActiveFileName() {
        // -------------------------------------------------
        // 1) Parent appender supplies an explicit file name.
        // -------------------------------------------------
        DummyAppender appenderWithFile = new DummyAppender();
        appenderWithFile.setFile("logs/app.log");

        TimeBasedRollingPolicy policyWithFile = new TimeBasedRollingPolicy();
        policyWithFile.setContext(new ContextBase());
        policyWithFile.setParent(appenderWithFile);
        policyWithFile.setFileNamePattern(
                new FileNamePattern("logs/app-%d{yyyy-MM-dd}.log", null));
        policyWithFile.start();

        assertEquals("logs/app.log", policyWithFile.getActiveFileName());

        // -------------------------------------------------
        // 2) No explicit file name – the policy must generate one
        //    from the FileNamePattern.
        // -------------------------------------------------
        DummyAppender appenderWithoutFile = new DummyAppender();
        appenderWithoutFile.setFile(null); // no explicit file name

        TimeBasedRollingPolicy policyFromPattern = new TimeBasedRollingPolicy();
        policyFromPattern.setContext(new ContextBase());
        policyFromPattern.setParent(appenderWithoutFile);
        FileNamePattern pattern = new FileNamePattern("logs/app-%d{yyyy-MM-dd}.log", null);
        policyFromPattern.setFileNamePattern(pattern);
        policyFromPattern.start();

        String expected = "logs/app-" +
                new SimpleDateFormat("yyyy-MM-dd").format(new Date()) +
                ".log";

        assertEquals(expected, policyFromPattern.getActiveFileName());
    }

    /**
     * Minimal concrete implementation of {@link RollingFileAppenderBase}
     * required for the test. All lifecycle methods are no‑ops.
     */
    private static class DummyAppender extends RollingFileAppenderBase<Object> {
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }
    }
}
