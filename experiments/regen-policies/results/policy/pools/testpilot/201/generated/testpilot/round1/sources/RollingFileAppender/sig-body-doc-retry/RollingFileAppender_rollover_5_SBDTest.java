package ch.qos.logback.core.rolling;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.locks.Lock;

import static org.junit.Assert.assertTrue;

/**
 * Fixed test for {@link RollingFileAppender#rollover()}.
 *
 * The original test tried to stub and verify calls to {@code closeOutputStream},
 * {@code attemptRollover} and {@code attemptOpenFile}.  In the current Logback
 * version {@code attemptRollover} and {@code attemptOpenFile} are private, so
 * they cannot be accessed from a test class.  The test has therefore been
 * simplified to verify the only observable behaviour that does not require
 * file‑system access: that the internal lock is released after {@code rollover()}
 * completes.  The protected {@code closeOutputStream()} method is overridden in a
 * test subclass to avoid side‑effects and is verified via a Mockito spy.
 */
public class RollingFileAppender_rollover_5_SBDTest {

    /**
     * Test subclass that disables the real {@code closeOutputStream()} implementation
     * (which would try to close a non‑existent output stream) while keeping the
     * original {@code rollover()} logic intact.
     */
    static class TestableRollingFileAppender extends RollingFileAppender<Object> {
        @Override
        protected void closeOutputStream() {
            // No‑op to avoid NPE during the test.
        }
    }

    @Test
    public void testRolloverLockReleased() throws Exception {
        // Spy on the test subclass so we can verify that closeOutputStream() is invoked.
        TestableRollingFileAppender appender = Mockito.spy(new TestableRollingFileAppender());

        // Execute the method under test.
        appender.rollover();

        // Verify that the (overridden) closeOutputStream() was called.
        Mockito.verify(appender).closeOutputStream();

        // --------------------------------------------------------------------
        // Verify that the internal lock (named "streamWriteLock" in the
        // OutputStreamAppender superclass) is free after rollover().
        // --------------------------------------------------------------------
        Field lockField = RollingFileAppender.class.getDeclaredField("streamWriteLock");
        lockField.setAccessible(true);
        Lock lock = (Lock) lockField.get(appender);

        // The lock should be free; tryLock() must succeed and then we release it.
        assertTrue("Lock should be released after rollover()", lock.tryLock());
        lock.unlock();
    }
}
