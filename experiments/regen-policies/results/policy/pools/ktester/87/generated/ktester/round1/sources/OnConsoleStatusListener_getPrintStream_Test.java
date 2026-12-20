package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class OnConsoleStatusListener_getPrintStream_Test {

    private OnConsoleStatusListener listener;

    /**
     * Keep the original System.out so we can restore it after each test.
     */
    private PrintStream originalOut;

    /**
     * Custom subclass of {@link PrintStream} used to verify that
     * {@code getPrintStream()} returns the exact runtime type that System.out
     * currently holds.
     */
    static class CustomPrintStream extends PrintStream {

        CustomPrintStream(OutputStream out) {
            super(out);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the original System.out before each test.
        originalOut = System.out;
        listener = new OnConsoleStatusListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original System.out to avoid side‑effects for other tests.
        System.setOut(originalOut);
        listener = null;
    }

    @Test
    void getPrintStream_returnsSystemOut() {
        // Given – the listener is already instantiated in @BeforeEach
        // When
        PrintStream result = listener.getPrintStream();
        // Then
        assertNotNull(result, "PrintStream should not be null");
        assertSame(System.out, result, "getPrintStream() must return System.out");
    }

    @Test
    void getPrintStream_isConsistentAcrossCalls() {
        // Given – listener from @BeforeEach
        // When
        PrintStream firstCall = listener.getPrintStream();
        PrintStream secondCall = listener.getPrintStream();
        // Then
        assertSame(firstCall, secondCall, "Multiple calls should return the same PrintStream instance");
    }

    @Test
    void getPrintStream_reflectsRedirectionToCustomPrintStream() {
        // Given – redirect System.out to a custom PrintStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream custom = new PrintStream(baos);
        System.setOut(custom);
        // When
        PrintStream result = listener.getPrintStream();
        // Then
        assertSame(custom, result, "After redirection, getPrintStream() must return the new System.out");
    }

    @Test
    void getPrintStream_multipleRedirections_lastOneWins() {
        // First redirection
        PrintStream first = new PrintStream(new ByteArrayOutputStream());
        System.setOut(first);
        // Second redirection
        PrintStream second = new PrintStream(new ByteArrayOutputStream());
        System.setOut(second);
        // When
        PrintStream result = listener.getPrintStream();
        // Then
        assertSame(second, result, "The method should always return the latest System.out (second redirection)");
    }

    @Test
    void getPrintStream_restoresOriginalAfterReset() {
        // Save original (already saved in originalOut)
        PrintStream original = System.out;
        // Redirect to a custom stream
        PrintStream custom = new PrintStream(new ByteArrayOutputStream());
        System.setOut(custom);
        assertSame(custom, listener.getPrintStream(), "During redirection we should see the custom stream");
        // Restore original
        System.setOut(original);
        // When
        PrintStream result = listener.getPrintStream();
        // Then
        assertSame(original, result, "After restoring, getPrintStream() must return the original System.out");
    }

    @Test
    void getPrintStream_returnsCustomSubclassInstance() {
        // Given – set System.out to an instance of a subclass
        CustomPrintStream custom = new CustomPrintStream(new ByteArrayOutputStream());
        System.setOut(custom);
        // When
        PrintStream result = listener.getPrintStream();
        // Then
        assertSame(custom, result, "Should return the exact custom subclass instance");
        assertTrue(result instanceof CustomPrintStream, "Returned PrintStream must be an instance of CustomPrintStream");
    }

    @Test
    void getPrintStream_visibilityAcrossThreads_afterRedirection() throws Exception {
        // Given – redirect System.out to a custom stream
        PrintStream custom = new PrintStream(new ByteArrayOutputStream());
        System.setOut(custom);
        int threadCount = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        List<PrintStream> results = new CopyOnWriteArrayList<>();
        // Launch several threads that wait for the latch, then call getPrintStream()
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    // ensure all threads start at the same moment
                    startLatch.await();
                    results.add(listener.getPrintStream());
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
        assertTrue(doneLatch.await(2, TimeUnit.SECONDS), "Threads did not finish in time");
        executor.shutdownNow();
        // Then – every thread must have received the same custom PrintStream instance
        assertEquals(threadCount, results.size(), "We should have a result from each thread");
        PrintStream first = results.get(0);
        for (PrintStream ps : results) {
            assertSame(custom, ps, "All threads must see the same redirected PrintStream instance");
            assertSame(first, ps, "All returned references must be identical (reference equality)");
        }
    }
}