package ch.qos.logback.core.status;

import ch.qos.logback.core.status.NopStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link NopStatusListener}.
 *
 * The listener is a no‑operation implementation of {@link StatusListener};
 * therefore the tests focus on the *absence* of side‑effects and on the
 * contract of the default method {@code isResetResistant()}.
 */
public class NopStatusListenerTest {

    /**
     * Verify that calling {@code addStatusEvent(null)} does not throw
     * any exception.  The method is specified to be a no‑op, so a
     * {@code null} argument is acceptable.
     */
    @Test
    public void testAddStatusEventWithNull() {
        StatusListener listener = new NopStatusListener();
        // Should complete silently – no exception expected
        listener.addStatusEvent(null);
    }

    /**
     * Repeatedly invoke {@code addStatusEvent} with a {@code null}
     * argument to ensure the method remains a no‑op under repeated use.
     */
    @Test
    public void testAddStatusEventRepeatedCalls() {
        StatusListener listener = new NopStatusListener();
        for (int i = 0; i < 100; i++) {
            listener.addStatusEvent(null);
        }
        // No assertion needed – the test will fail if an exception is thrown
    }

    /**
     * Simple concurrency test: two threads call {@code addStatusEvent}
     * simultaneously.  Because the implementation does nothing, the
     * only thing we can verify is that no exception is thrown and the
     * method returns normally.
     */
    @Test
    public void testAddStatusEventConcurrentCalls() throws InterruptedException {
        final StatusListener listener = new NopStatusListener();

        Runnable task = new Runnable() {
            @Override
            public void run() {
                // each thread calls the method many times
                for (int i = 0; i < 1000; i++) {
                    listener.addStatusEvent(null);
                }
            }
        };

        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);
        t1.start();
        t2.start();
        t1.join();
        t2.join();

        // If we reach this point without an exception, the concurrency test passes
    }

    /**
     * Verify the default implementation of {@code isResetResistant()}
     * returns {@code false}.
     */
    @Test
    public void testIsResetResistantDefault() {
        StatusListener listener = new NopStatusListener();
        assertFalse("NopStatusListener should not be reset‑resistant", listener.isResetResistant());
    }

    /**
     * Ensure that repeated calls to {@code isResetResistant()} are
     * consistent (always the same value).
     */
    @Test
    public void testIsResetResistantRepeatedCalls() {
        StatusListener listener = new NopStatusListener();
        boolean first = listener.isResetResistant();
        for (int i = 0; i < 20; i++) {
            assertEquals("isResetResistant() must be stable across calls", first, listener.isResetResistant());
        }
    }
}
