package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class RollingFileAppender_rollover_5_SBTest {

    /**
     * A thin subclass that records whether the three protected methods that
     * {@code RollingFileAppender#rollover()} invokes are called.  It also
     * exposes the internal lock so we can assert that it is released after the
     * method returns.
     */
    private static class TestAppender extends RollingFileAppender<Object> {
        boolean closeOutputStreamCalled = false;
        boolean attemptRolloverCalled = false;
        boolean attemptOpenFileCalled = false;

        @Override
        protected void closeOutputStream() {
            closeOutputStreamCalled = true;
            // Do not actually close anything – the test does not need a real file.
        }

        @Override
        protected void attemptRollover() {
            attemptRolloverCalled = true;
            // Delegate to the (mocked) rolling policy if present.
            if (getRollingPolicy() != null) {
                getRollingPolicy().rollover();
            }
        }

        @Override
        protected void attemptOpenFile() {
            attemptOpenFileCalled = true;
            // Skip real file opening – we only care that the method is invoked.
        }

        /** Expose the lock state for assertions. */
        boolean isLockHeld() {
            return streamWriteLock.isLocked();
        }
    }

    @Test
    public void testRollover() {
        // -----------------------------------------------------------------
        // Arrange – create the appender and replace its collaborators with
        // mocks/overrides that let us observe the internal calls.
        // -----------------------------------------------------------------
        TestAppender appender = new TestAppender();

        // Minimal context required by the base class.
        appender.setContext(new ContextBase());

        // Set a dummy file name – the overridden attemptOpenFile() will not use it.
        appender.setFile("dummy.log");

        // Mock the RollingPolicy so that we can verify that its rollover() method
        // is invoked from attemptRollover().
        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);
        appender.setRollingPolicy(mockPolicy);

        // The appender must be started so that the internal lock is created.
        appender.start();

        // Ensure the lock is not held before we invoke rollover().
        assertFalse("Lock should be free before rollover()", appender.isLockHeld());

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        appender.rollover();

        // -----------------------------------------------------------------
        // Assert – verify that each of the three protected steps was executed
        // and that the lock was released afterwards.
        // -----------------------------------------------------------------
        assertTrue("closeOutputStream() should have been called", appender.closeOutputStreamCalled);
        assertTrue("attemptRollover() should have been called", appender.attemptRolloverCalled);
        assertTrue("attemptOpenFile() should have been called", appender.attemptOpenFileCalled);
        assertFalse("Lock must be released after rollover()", appender.isLockHeld());

        // Verify that the mocked RollingPolicy's rollover() method was indeed
        // invoked by our overridden attemptRollover().
        Mockito.verify(mockPolicy, Mockito.times(1)).rollover();

        // Clean up.
        appender.stop();
    }
}
