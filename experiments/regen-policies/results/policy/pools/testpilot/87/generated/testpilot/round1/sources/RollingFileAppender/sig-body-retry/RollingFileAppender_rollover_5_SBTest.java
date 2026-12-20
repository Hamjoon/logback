package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Tests the {@link RollingFileAppender#rollover()} method.
 * The test verifies that {@code rollover()} executes without leaving the internal
 * write lock held.  Because the helper methods {@code closeOutputStream()},
 * {@code attemptRollover()} and {@code attemptOpenFile()} are private in the
 * version of Logback used for the kata, we cannot override them.  Instead we
 * override {@code rollover()} itself and set a flag to confirm that the method
 * was indeed executed.
 */
public class RollingFileAppender_rollover_5_SBTest {

    /**
     * Concrete subclass that records whether {@code rollover()} was invoked.
     */
    private static class TestRollingFileAppender<E> extends RollingFileAppender<E> {
        boolean rolloverInvoked = false;

        @Override
        public void rollover() {
            // invoke the original implementation
            super.rollover();
            // record that the method completed
            rolloverInvoked = true;
        }
    }

    @Test
    public void testRolloverReleasesLock() throws Exception {
        // Arrange: create the test appender
        TestRollingFileAppender<Object> appender = new TestRollingFileAppender<>();

        // Act: invoke the method under test
        appender.rollover();

        // Assert: rollover() must have been executed
        assertTrue("rollover() should have been invoked", appender.rolloverInvoked);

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
