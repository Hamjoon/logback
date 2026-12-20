package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Unit tests for {@link NopStatusListener}.
 *
 * <p>The class under test is a no‑operation implementation of {@link StatusListener}.
 * The only behaviour we can verify is that:
 * <ul>
 *   <li>it implements the {@code StatusListener} interface,</li>
 *   <li>its {@code addStatusEvent(Status)} method never throws, even when passed {@code null},</li>
 *   <li>the default {@code isResetResistant()} method defined in {@code StatusListener} returns {@code false},</li>
 *   <li>multiple (including concurrent) invocations of {@code addStatusEvent} are harmless.</li>
 * </ul>
 *
 * <p>Because the library does not expose any concrete {@code Status} implementation,
 * we deliberately avoid creating our own implementation (the task forbids subclassing
 * or mocking library interfaces).  Therefore the tests only use {@code null} as the
 * argument to {@code addStatusEvent} – which is a valid edge case for a nop listener.</p>
 */
public class NopStatusListenerTest {

    /** The listener under test. */
    private final NopStatusListener listener = new NopStatusListener();

    @Test
    public void implementsStatusListener() {
        assertTrue("NopStatusListener should implement StatusListener",
                listener instanceof StatusListener);
    }

    @Test
    public void addStatusEvent_withNullDoesNotThrow() {
        // The method is specified to do nothing; passing null must not cause NPE.
        listener.addStatusEvent(null);
        // No assertion needed – the test will fail if an exception is thrown.
    }

    @Test
    public void isResetResistant_returnsFalseByDefault() {
        // The default method in the interface returns false unless overridden.
        assertFalse("Default isResetResistant should be false",
                listener.isResetResistant());
    }

    @Test
    public void multipleAddStatusEventCallsAreHarmless() {
        // Call the method many times in a row; still no exception should be thrown.
        for (int i = 0; i < 1000; i++) {
            listener.addStatusEvent(null);
        }
    }

    @Test
    public void concurrentAddStatusEventCallsDoNotThrow() throws InterruptedException {
        final int threadCount = 20;
        final int callsPerThread = 500;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);

        for (int t = 0; t < threadCount; t++) {
            executor.submit(() -> {
                try {
                    startLatch.await();               // wait for the go‑signal
                    for (int i = 0; i < callsPerThread; i++) {
                        listener.addStatusEvent(null);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        // Release all threads simultaneously
        startLatch.countDown();
        // Wait for all threads to finish
        doneLatch.await();
        executor.shutdownNow(); // clean up

        // If any thread had thrown, the test would have failed already.
        // No explicit assertions are required.
    }
}
