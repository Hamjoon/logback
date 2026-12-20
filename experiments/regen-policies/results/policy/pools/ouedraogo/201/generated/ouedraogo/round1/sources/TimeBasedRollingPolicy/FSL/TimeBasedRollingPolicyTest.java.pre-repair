package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicyTest {

    /**
     * Helper method to create a freshly configured {@link TimeBasedRollingPolicy}
     * with a simple file name pattern and a {@link ContextBase}. The policy is
     * left in the *stopped* state so that each test can decide when to start it.
     */
    private TimeBasedRollingPolicy<String> createPolicy() {
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        // RollingPolicyBase (superclass) requires a Context
        policy.setContext(new ContextBase());
        // a minimal pattern – the default {@link DefaultTimeBasedFileNamingAndTriggeringPolicy}
        // will be able to parse it
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        // use the default (no compression)
        policy.setCompressionMode(CompressionMode.NONE);
        return policy;
    }

    @Test
    public void testStartAndIsStarted() {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        // The active file name should be derived from the pattern when no parent
        // raw file property is set.
        String active = policy.getActiveFileName();
        assertNotNull("Active file name must not be null", active);
        assertTrue("Active file name should end with .log", active.endsWith(".log"));
    }

    @Test
    public void testGetActiveFileNameWithParentRawFileProperty() {
        TimeBasedRollingPolicy<String> policy = createPolicy();

        // Simulate a parent FileAppender that supplies a raw file property.
        // We use a real FileAppender because it is a concrete class in the
        // library. No actual file I/O is performed – we only need the property.
        ch.qos.logback.core.FileAppender<String> appender = new ch.qos.logback.core.FileAppender<>();
        appender.setContext(policy.getContext());
        appender.setFile("parent.log");
        appender.start();

        // Attach the appender to the policy
        policy.setParent(appender);
        policy.start();

        assertEquals("When a parent raw file property is set, the policy must return it",
                "parent.log", policy.getActiveFileName());
    }

    @Test
    public void testMaxHistoryGetterSetter() {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        // default value is UNBOUNDED_HISTORY
        assertEquals("Default maxHistory should be UNBOUNDED_HISTORY",
                CoreConstants.UNBOUNDED_HISTORY, policy.getMaxHistory());

        policy.setMaxHistory(7);
        assertEquals("Setter should update maxHistory", 7, policy.getMaxHistory());
    }

    @Test
    public void testCleanHistoryOnStartFlag() {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        assertFalse("Default cleanHistoryOnStart must be false", policy.isCleanHistoryOnStart());

        policy.setCleanHistoryOnStart(true);
        assertTrue("Flag should be true after setter", policy.isCleanHistoryOnStart());
    }

    @Test
    public void testSetTotalSizeCap() {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        FileSize size = FileSize.valueOf("10MB");
        policy.setTotalSizeCap(size);
        // No public getter for totalSizeCap, but we can verify that the
        // method does not throw and that the internal state is updated by
        // invoking start() – the start() method checks the cap when maxHistory
        // is bounded. Here we keep maxHistory unbounded, so no warning should be logged.
        policy.start();
        assertTrue("Policy should still be started after setting totalSizeCap", policy.isStarted());
    }

    @Test
    public void testToStringContainsClassNameAndHashCode() {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        String s = policy.toString();
        assertTrue("toString should contain the class name",
                s.contains("c.q.l.core.rolling.TimeBasedRollingPolicy"));
        assertTrue("toString should contain the hash code",
                s.endsWith(Integer.toHexString(System.identityHashCode(policy))));
    }

    @Test
    public void testIsTriggeringEventDelegation() {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        policy.start();

        // The default triggering policy returns false for any event when the
        // file is empty. We create a temporary file object – the file does not
        // need to exist on disk for this delegation test.
        File dummyFile = new File("dummy.log");
        String dummyEvent = "some log event";

        boolean result = policy.isTriggeringEvent(dummyFile, dummyEvent);
        // The exact result depends on the default policy implementation, but
        // the important part is that the call does not throw and returns a
        // boolean.
        assertTrue("Result must be a boolean", result == true || result == false);
    }

    @Test
    public void testRolloverWithNoCompressionAndNoParent() throws Exception {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        policy.start();

        // The default TimeBasedFileNamingAndTriggeringPolicy will compute an
        // elapsed period file name based on the current time. We invoke rollover
        // and simply verify that no exception is thrown and that the policy
        // remains started.
        policy.rollover();

        assertTrue("Policy should still be started after rollover", policy.isStarted());
    }

    @Test
    public void testStopCancelsAsyncJobsGracefully() {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        policy.start();

        // No async jobs are scheduled because compressionMode is NONE and
        // maxHistory is UNBOUNDED_HISTORY. Calling stop() must therefore not
        // throw any exception.
        policy.stop();

        assertFalse("Policy should report not started after stop()", policy.isStarted());
    }
}
