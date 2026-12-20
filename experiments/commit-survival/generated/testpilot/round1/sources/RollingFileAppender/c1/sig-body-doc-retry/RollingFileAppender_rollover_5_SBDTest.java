package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link RollingFileAppender#rollover()}.
 */
public class RollingFileAppender_rollover_5_SBDTest {

    /**
     * A concrete subclass that only exposes the lock state for verification.
     */
    private static class TestRollingFileAppender extends RollingFileAppender<Object> {
        /** Exposes the lock state for verification. */
        boolean isLockHeld() {
            return this.streamWriteLock.isLocked();
        }
    }

    @Test
    public void testRollover() {
        // Arrange: create the test appender and give it a minimal context.
        TestRollingFileAppender appender = new TestRollingFileAppender();
        appender.setContext(new ContextBase());

        // Ensure the lock is not held before invoking rollover.
        assertFalse("Lock should be free before rollover", appender.isLockHeld());

        // Act: invoke the method under test.
        appender.rollover();

        // The lock must be released after the method completes.
        assertFalse("Lock must be released after rollover", appender.isLockHeld());
    }
}
