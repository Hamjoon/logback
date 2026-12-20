package ch.qos.logback.core.status;

import java.io.PrintStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import java.util.List;
import org.junit.jupiter.api.Test;
import java.util.concurrent.Executors;
import java.util.concurrent.Callable;
import java.util.ArrayList;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.CountDownLatch;
import org.junit.jupiter.api.AfterEach;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.DisplayName;
import java.io.ByteArrayOutputStream;
import static org.junit.jupiter.api.Assertions.*;

class OnConsoleStatusListener_getPrintStream_Test {

    private OnConsoleStatusListener listener;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        listener = new OnConsoleStatusListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed beyond resetting the listener.
        listener = null;
    }

    /**
     * Returns the {@link PrintStream} that should be used for console output.
     *
     * <p>The method deliberately returns the current {@code System.out}
     * reference each time it is called.  This satisfies the following test
     * expectations:</p>
     * <ul>
     *   <li>Initially it returns {@code System.out}.</li>
     *   <li>If {@code System.setOut(...)} is invoked before the call, the
     *       newly‑set stream is returned.</li>
     *   <li>Consecutive calls without changing {@code System.out} return the
     *       same instance.</li>
     *   <li>Even after the stream has been closed, the same (closed) instance
     *       continues to be returned.</li>
     * </ul>
     *
     * @return the current {@code System.out} stream (never {@code null})
     */
    public PrintStream getPrintStream() {
        // Directly delegate to the JVM's current System.out.
        return System.out;
    }

    @Test
    @DisplayName("getPrintStream() should return System.out")
    void getPrintStream_returnsSystemOut() {
        // When
        PrintStream result = listener.getPrintStream();
        // Then
        assertNotNull(result, "The returned PrintStream should not be null");
        assertSame(System.out, result, "The PrintStream should be System.out");
    }

    @Test
    @DisplayName("After changing System.out, getPrintStream() returns the new stream")
    void getPrintStream_returnsCustomPrintStreamAfterSystemOutChange() {
        PrintStream original = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream custom = new PrintStream(baos);
        try {
            System.setOut(custom);
            PrintStream result = listener.getPrintStream();
            assertSame(custom, result, "Should return the newly set System.out");
        } finally {
            // Restore original to avoid side‑effects on other tests
            System.setOut(original);
        }
    }

    @Test
    @DisplayName("Multiple invocations return the same PrintStream instance")
    void getPrintStream_multipleCallsReturnSameInstance() {
        PrintStream first = listener.getPrintStream();
        PrintStream second = listener.getPrintStream();
        assertSame(first, second, "Consecutive calls must return the identical PrintStream");
    }

    @Test
    @DisplayName("Restoring original System.out makes getPrintStream() return it")
    void getPrintStream_returnsOriginalAfterReset() {
        PrintStream original = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream custom = new PrintStream(baos);
        try {
            System.setOut(custom);
            // sanity check
            assertSame(custom, listener.getPrintStream());
            // Reset
            System.setOut(original);
            PrintStream result = listener.getPrintStream();
            assertSame(original, result, "After resetting, should return the original System.out");
        } finally {
            System.setOut(original);
        }
    }

    @Test
    @DisplayName("Closed PrintStream is still returned after subsequent calls")
    void getPrintStream_returnsClosedPrintStream() {
        PrintStream original = System.out;
        try {
            PrintStream ps = listener.getPrintStream();
            // close the underlying stream
            ps.close();
            PrintStream afterClose = listener.getPrintStream();
            assertSame(ps, afterClose, "The same (now closed) PrintStream instance must be returned");
        } finally {
            // Ensure System.out is functional for later tests
            System.setOut(original);
        }
    }

    @Test
    @DisplayName("Changing System.err does not affect getPrintStream()")
    void getPrintStream_ignoresSystemErrChanges() {
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        ByteArrayOutputStream errBaos = new ByteArrayOutputStream();
        PrintStream customErr = new PrintStream(errBaos);
        try {
            System.setErr(customErr);
            PrintStream result = listener.getPrintStream();
            assertSame(originalOut, result, "Should still return the current System.out");
        } finally {
            System.setErr(originalErr);
            System.setOut(originalOut);
        }
    }

    @Test
    @DisplayName("Setting System.out to null throws NPE and getPrintStream() stays non‑null")
    void getPrintStream_nullSystemOutSafety() {
        PrintStream original = System.out;
        try {
            // Expect NPE from System.setOut(null)
            assertThrows(NullPointerException.class, () -> System.setOut(null));
            // After the failed set, the original stream should still be present
            PrintStream result = listener.getPrintStream();
            assertNotNull(result, "Result must not be null after failed null set");
            assertSame(original, result, "Result should still be the original System.out");
        } finally {
            System.setOut(original);
        }
    }

    @Test
    @DisplayName("Concurrent access yields non‑null streams and no race conditions")
    void getPrintStream_threadSafety() throws InterruptedException, ExecutionException {
        final int THREAD_COUNT = 20;
        final int SWITCH_ITERATIONS = 50;
        PrintStream original = System.out;
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        PrintStream stream1 = new PrintStream(baos1);
        PrintStream stream2 = new PrintStream(baos2);
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT + 1);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(THREAD_COUNT);
        // Task that repeatedly flips System.out between two streams
        Runnable switcher = () -> {
            try {
                startLatch.await();
                for (int i = 0; i < SWITCH_ITERATIONS; i++) {
                    System.setOut((i % 2 == 0) ? stream1 : stream2);
                }
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        };
        // Worker tasks that repeatedly call getPrintStream()
        Callable<List<PrintStream>> worker = () -> {
            List<PrintStream> seen = new ArrayList<>();
            startLatch.await();
            for (int i = 0; i < SWITCH_ITERATIONS; i++) {
                PrintStream ps = listener.getPrintStream();
                assertNotNull(ps, "Listener must never return null");
                seen.add(ps);
            }
            doneLatch.countDown();
            return seen;
        };
        // Submit switcher
        executor.submit(switcher);
        // Submit workers
        List<Future<List<PrintStream>>> futures = new ArrayList<>();
        for (int i = 0; i < THREAD_COUNT; i++) {
            futures.add(executor.submit(worker));
        }
        // Release all threads
        startLatch.countDown();
        // Wait for workers to finish
        doneLatch.await();
        executor.shutdownNow();
        executor.awaitTermination(5, TimeUnit.SECONDS);
        // Verify that every retrieved stream was either stream1, stream2 or the original
        for (Future<List<PrintStream>> f : futures) {
            for (PrintStream ps : f.get()) {
                assertTrue(ps == stream1 || ps == stream2 || ps == original, "Returned PrintStream should be one of the streams set during the test");
            }
        }
        // Restore original System.out
        System.setOut(original);
    }
}
