package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link RollingFileAppender#rollover()}.
 */
public class RollingFileAppender_rollover_5_SBDTest {

    /**
     * A concrete subclass that records calls to the protected methods used by {@code rollover()}.
     */
    private static class TestRollingFileAppender extends RollingFileAppender<Object> {
        boolean closeCalled = false;
        boolean attemptRolloverCalled = false;
        boolean attemptOpenFileCalled = false;

        @Override
        protected void closeOutputStream() {
            closeCalled = true;
        }

        @Override
        protected void attemptRollover() {
            attemptRolloverCalled = true;
        }

        @Override
        protected void attemptOpenFile() {
            attemptOpenFileCalled = true;
        }

        /** Exposes the lock state for verification. */
        boolean isLockHeld() {
            return this.streamWriteLock.isLocked();
        }
    }

    @Test
    public void testRollover() {
        // Arrange: create the test appender and give it a minimal context.
        TestRollingFileAppender appender = new TestRollingFileAppender();
        appender.setContext(ContextUtil.getContext());

        // Ensure the lock is not held before invoking rollover.
        assertFalse("Lock should be free before rollover", appender.isLockHeld());

        // Act: invoke the method under test.
        appender.rollover();

        // Assert: the three protected steps must have been executed.
        assertTrue("closeOutputStream should have been called", appender.closeCalled);
        assertTrue("attemptRollover should have been called", appender.attemptRolloverCalled);
        assertTrue("attemptOpenFile should have been called", appender.attemptOpenFileCalled);

        // The lock must be released after the method completes.
        assertFalse("Lock must be released after rollover", appender.isLockHeld());
    }
}
