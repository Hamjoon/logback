package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.concurrent.locks.ReentrantLock;
import java.lang.reflect.Field;

/**
 * Tests the {@code rollover()} method of {@link RollingFileAppender}.
 * The test verifies that the three internal steps – closing the current
 * output stream, attempting the rollover and reopening the file – are
 * invoked exactly once and that the internal write lock is released
 * after the method returns.
 */
public class RollingFileAppender_rollover_5_SBTest {

    @Test
    public void testRollover() {
        // Create a spy so we can verify protected method invocations.
        RollingFileAppender<Object> appender = Mockito.spy(new RollingFileAppender<>());

        // Minimal configuration required for start().
        appender.setContext(new ContextUtil().getContext());
        appender.setFile("target/rollingfileappender_test.log");
        appender.start();

        // Stub the three protected methods to avoid real file I/O.
        Mockito.doNothing().when(appender).closeOutputStream();
        Mockito.doNothing().when(appender).attemptRollover();
        Mockito.doNothing().when(appender).attemptOpenFile();

        // Call the method under test.
        appender.rollover();

        // Verify that each step was executed exactly once.
        Mockito.verify(appender, Mockito.times(1)).closeOutputStream();
        Mockito.verify(appender, Mockito.times(1)).attemptRollover();
        Mockito.verify(appender, Mockito.times(1)).attemptOpenFile();

        // Ensure the internal write lock has been released.
        try {
            Field lockField = appender.getClass()
                    .getSuperclass()               // OutputStreamAppender
                    .getDeclaredField("streamWriteLock");
            lockField.setAccessible(true);
            ReentrantLock lock = (ReentrantLock) lockField.get(appender);
            // The lock should be free; tryLock() must succeed.
            assertTrue("streamWriteLock should be released after rollover", lock.tryLock());
            // Release the lock we just acquired.
            lock.unlock();
        } catch (Exception e) {
            fail("Unable to inspect streamWriteLock: " + e);
        }

        // Clean up.
        appender.stop();
    }
}
