package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.util.concurrent.locks.ReentrantLock;
import java.lang.reflect.Field;

/**
 * Tests the {@code rollover()} method of {@link RollingFileAppender}.
 * The test verifies that the internal write lock is released after the
 * method returns.  The appender is exercised without performing any real
 * I/O by not starting it and by using a temporary file name.
 */
public class RollingFileAppender_rollover_5_SBTest {

    @Test
    public void testRolloverReleasesWriteLock() throws Exception {
        // Create the appender instance.
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Minimal configuration – only a context and a file name are required
        // for the internal logic to run without throwing NPEs.
        appender.setContext(new ContextBase());
        File temp = File.createTempFile("rollingfileappender_test", ".log");
        temp.deleteOnExit();
        appender.setFile(temp.getAbsolutePath());

        // Invoke the method under test.
        appender.rollover();

        // -----------------------------------------------------------------
        // Verify that the internal write lock (in the superclass
        // OutputStreamAppender) has been released.
        // -----------------------------------------------------------------
        // The lock field is named "streamWriteLock" in OutputStreamAppender.
        Field lockField = appender.getClass()
                .getSuperclass()               // OutputStreamAppender
                .getDeclaredField("streamWriteLock");
        lockField.setAccessible(true);
        ReentrantLock lock = (ReentrantLock) lockField.get(appender);

        // The lock should be free; tryLock() must succeed.
        assertTrue("streamWriteLock should be released after rollover", lock.tryLock());

        // Release the lock we just acquired to keep the test clean.
        lock.unlock();

        // Clean up the appender (no real resources were opened, but this is
        // good practice).
        appender.stop();
    }
}
