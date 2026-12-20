package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getConfigurationLock_17_STest {

    @Test
    public void testGetConfigurationLock() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: retrieve the configuration lock twice
        Object lockFirstCall = context.getConfigurationLock();
        Object lockSecondCall = context.getConfigurationLock();

        // Assert: the lock should never be null
        assertNotNull("Configuration lock must not be null", lockFirstCall);

        // Assert: both calls must return the exact same object (identity)
        assertSame("Subsequent calls must return the same lock instance",
                lockFirstCall, lockSecondCall);

        // Additional sanity check: the lock should be usable for synchronization
        final StringBuilder sb = new StringBuilder();
        Thread t1 = new Thread(() -> {
            synchronized (lockFirstCall) {
                sb.append("A");
                // simulate work
                try { Thread.sleep(50); } catch (InterruptedException ignored) {}
                sb.append("B");
            }
        });

        Thread t2 = new Thread(() -> {
            synchronized (lockFirstCall) {
                sb.append("C");
                // simulate work
                try { Thread.sleep(50); } catch (InterruptedException ignored) {}
                sb.append("D");
            }
        });

        t1.start();
        t2.start();
        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            fail("Threads were interrupted");
        }

        // The synchronized block guarantees that the characters are appended in
        // a non‑interleaved order. The exact order depends on which thread acquires
        // the lock first, but the sequence must be either "ABCD" or "CDAB".
        String result = sb.toString();
        assertTrue("Result should be either 'ABCD' or 'CDAB', but was: " + result,
                "ABCD".equals(result) || "CDAB".equals(result));
    }
}
