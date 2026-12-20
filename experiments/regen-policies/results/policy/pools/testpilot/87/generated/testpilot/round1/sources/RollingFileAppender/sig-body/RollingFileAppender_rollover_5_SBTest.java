package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingFileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Tests the {@link RollingFileAppender#rollover()} method.
 * The test verifies that the three protected helper methods
 * {@code closeOutputStream()}, {@code attemptRollover()} and {@code attemptOpenFile()}
 * are invoked and that the internal write lock is released after the call.
 */
public class RollingFileAppender_rollover_5_SBTest {

    /**
     * A concrete subclass that records whether the protected methods have been called.
     */
    private static class TestRollingFileAppender<E> extends RollingFileAppender<E> {
        boolean closeCalled = false;
        boolean rolloverCalled = false;
        boolean openCalled = false;

        @Override
        protected void closeOutputStream() {
            closeCalled = true;
        }

        @Override
        protected void attemptRollover() {
            rolloverCalled = true;
        }

        @Override
        protected void attemptOpenFile() {
            openCalled = true;
        }
    }

    @Test
    public void testRollover() throws Exception {
        // Arrange: create the test appender
        TestRollingFileAppender<Object> appender = new TestRollingFileAppender<>();

        // Act: invoke the method under test
        appender.rollover();

        // Assert: each of the three helper methods must have been called
        assertTrue("closeOutputStream() should have been called", appender.closeCalled);
        assertTrue("attemptRollover() should have been called", appender.rolloverCalled);
        assertTrue("attemptOpenFile() should have been called", appender.openCalled);

        // Additionally verify that the internal write lock is not held after rollover
        // The lock is defined in OutputStreamAppender (a superclass of RollingFileAppender)
        Field lockField = null;
        Class<?> cls = appender.getClass();
        while (cls != null && lockField == null) {
            try {
                lockField = cls.getDeclaredField("streamWriteLock");
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        assertNotNull("Could not locate streamWriteLock field via reflection", lockField);
        lockField.setAccessible(true);
        ReentrantLock lock = (ReentrantLock) lockField.get(appender);
        assertFalse("streamWriteLock must be released after rollover()", lock.isLocked());
    }
}
