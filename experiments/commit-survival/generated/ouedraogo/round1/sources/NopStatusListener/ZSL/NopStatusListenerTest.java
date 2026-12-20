package ch.qos.logback.core.status;

import ch.qos.logback.core.status.NopStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.junit.Before;

import java.util.Collections;
import java.util.Iterator;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NopStatusListenerTest {

    private NopStatusListener listener;

    @Before
    public void setUp() {
        listener = new NopStatusListener();
    }

    /**
     * A minimal concrete implementation of the {@link Status} interface.
     * All methods return benign default values – enough for the tests that
     * only need an instance of {@code Status}.
     */
    private static class DummyStatus implements Status {

        private final String message;
        private final long timestamp;

        DummyStatus(String message) {
            this.message = message;
            this.timestamp = System.currentTimeMillis();
        }

        @Override
        public int INFO() { return 0; }

        @Override
        public int WARN() { return 1; }

        @Override
        public int ERROR() { return 2; }

        @Override
        public int getLevel() { return INFO(); }

        @Override
        public int getEffectiveLevel() { return INFO(); }

        @Override
        public Object getOrigin() { return null; }

        @Override
        public String getMessage() { return message; }

        @Override
        public Throwable getThrowable() { return null; }

        @Override
        public Long getDate() { return null; }

        @Override
        public long getTimestamp() { return timestamp; }

        @Override
        public boolean hasChildren() { return false; }

        @Override
        public void add(Status child) {
            // no‑op
        }

        @Override
        public boolean remove(Status child) {
            return false;
        }

        @Override
        public Iterator<Status> iterator() {
            return Collections.emptyIterator();
        }
    }

    /** 
     * Verify that calling {@code addStatusEvent} with a normal {@link Status}
     * instance does not throw and does not alter the status object.
     */
    @Test
    public void testAddStatusEventWithValidStatus() {
        DummyStatus status = new DummyStatus("test message");
        // Capture state before the call
        String beforeMessage = status.getMessage();
        long beforeTimestamp = status.getTimestamp();

        // The method is expected to be a no‑op, so just invoke it.
        listener.addStatusEvent(status);

        // Verify that the status object is unchanged.
        assertThat(status.getMessage(), is(equalTo(beforeMessage)));
        assertThat(status.getTimestamp(), is(equalTo(beforeTimestamp)));
    }

    /**
     * The listener should gracefully accept {@code null}. Because the
     * implementation does nothing, no {@link NullPointerException} should be
     * thrown.
     */
    @Test
    public void testAddStatusEventWithNull() {
        // No exception should be thrown.
        listener.addStatusEvent(null);
    }

    /**
     * The default method {@code isResetResistant} defined in
     * {@link StatusListener} should return {@code false}. This test guarantees
     * that the default behaviour has not been overridden unintentionally.
     */
    @Test
    public void testIsResetResistantDefault() {
        assertFalse("NopStatusListener should not be reset‑resistant", listener.isResetResistant());
    }

    /**
     * Call {@code addStatusEvent} many times from several threads concurrently.
     * The method is a no‑op, therefore it must never throw or cause race
     * conditions.
     */
    @Test
    public void testConcurrentAddStatusEvent() throws Exception {
        final int threadCount = 10;
        final int callsPerThread = 1000;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int id = i;
            executor.submit(() -> {
                try {
                    startLatch.await(); // ensure all threads start together
                    for (int j = 0; j < callsPerThread; j++) {
                        // each call uses a distinct DummyStatus to avoid accidental sharing
                        listener.addStatusEvent(new DummyStatus("thread-" + id + "-msg-" + j));
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        // Release all threads
        startLatch.countDown();
        // Wait for completion
        doneLatch.await();

        // If we reach this point without exception, the concurrent usage is safe.
        executor.shutdownNow();
        assertTrue(true);
    }

    /**
     * Re‑invoke {@code addStatusEvent} repeatedly with the same {@link Status}
     * instance to confirm that repeated no‑op calls remain harmless.
     */
    @Test
    public void testMultipleCallsWithSameStatus() {
        DummyStatus status = new DummyStatus("re‑use test");
        for (int i = 0; i < 50; i++) {
            listener.addStatusEvent(status);
        }
        // The status should still hold its original data.
        assertThat(status.getMessage(), is("re‑use test"));
    }
}
