package ch.qos.logback.core.testUtil;

import java.io.IOException;
import java.io.PrintStream;
import java.util.concurrent.Future;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import java.util.List;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.CountDownLatch;
import org.junit.jupiter.api.AfterEach;
import java.util.concurrent.TimeUnit;
import org.mockito.Mock;
import java.util.concurrent.Executors;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
class XTeeOutputStream_isClosed_Test {

    @Mock
    private PrintStream // dependency for the constructor
    mockTargetPrintStream;

    // system under test
    private XTeeOutputStream xteeOutputStream;

    /**
     * The wrapped {@link PrintStream}.
     */
    private final PrintStream target;

    /**
     * Tracks whether {@link #close()} has been invoked.
     */
    private volatile boolean closed = false;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test using the mocked PrintStream
        xteeOutputStream = new XTeeOutputStream(mockTargetPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the stream is closed after each test to avoid resource leaks
        try {
            xteeOutputStream.close();
        } catch (IOException ignored) {
            // Ignored – the close operation is not the focus of these tests
        }
    }

    /**
     * Returns {@code true} if {@link #close()} has been called on this instance.
     *
     * @return {@code true} if the stream is closed, {@code false} otherwise
     */
    public boolean isClosed() {
        return closed;
    }

    @Test
    void isClosed_ShouldReturnFalse_ForNewInstance() {
        // group: initialState
        // description: A newly created XTeeOutputStream should report closed == false before any operation.
        boolean result = xteeOutputStream.isClosed();
        assertFalse(result, "A newly created XTeeOutputStream must report not closed");
    }

    @Test
    void isClosed_ShouldReturnTrue_AfterCloseIsCalled() throws IOException {
        // group: afterSingleClose
        // description: After invoking close() once, XTeeOutputStream.isClosed() must return true.
        // this should set the internal 'closed' flag
        xteeOutputStream.close();
        boolean result = xteeOutputStream.isClosed();
        assertTrue(result, "After close() is invoked, XTeeOutputStream must report closed");
    }

    @Test
    void isClosed_ShouldRemainTrue_AfterMultipleCloseCalls() throws IOException {
        // group: afterMultipleCloseCalls
        // description: Calling close() repeatedly must leave the closed flag true; isClosed() should still return true after the second call.
        // first close
        xteeOutputStream.close();
        // second close – should be idempotent
        xteeOutputStream.close();
        boolean result = xteeOutputStream.isClosed();
        assertTrue(result, "After multiple close() calls, XTeeOutputStream must still report closed");
    }

    @Test
    void isClosed_ShouldBeTrue_EvenWhenUnderlyingStreamThrowsOnClose() {
        // group: closeWhenUnderlyingStreamThrows
        // description: If the underlying TeeOutputStream throws IOException during close,
        // XTeeOutputStream should still set its closed flag to true.
        // Arrange – make the mocked PrintStream throw when close() is invoked.
        doThrow(new IOException("simulated underlying failure")).when(mockTargetPrintStream).close();
        // Act – invoke close and swallow the expected IOException.
        try {
            xteeOutputStream.close();
        } catch (IOException ignored) {
            // Expected – we only care about the closed flag.
        }
        // Assert – closed flag must be true despite the exception.
        assertTrue(xteeOutputStream.isClosed(), "Even when the underlying stream throws, XTeeOutputStream must report closed");
    }

    @Test
    void isClosed_ShouldBeTrue_AfterConcurrentCloseInvocations() throws InterruptedException {
        // group: threadSafetyDuringConcurrentClose
        // description: When close() is invoked concurrently from multiple threads,
        // the closed flag must end up true and never revert to false.
        int threadCount = 10;
        var executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        List<Future<?>> futures = new ArrayList<>();
        // Each task waits on startLatch, then calls close() and counts down.
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                try {
                    // ensure all threads start close() together
                    startLatch.await();
                    xteeOutputStream.close();
                } catch (Exception ignored) {
                    // Any exception is ignored – we only verify the final state.
                } finally {
                    doneLatch.countDown();
                }
                return null;
            }));
        }
        // Release all threads simultaneously.
        startLatch.countDown();
        // Wait for all threads to finish.
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All close() threads should finish within the timeout");
        // Shut down the executor cleanly.
        executor.shutdownNow();
        // Verify that the closed flag is true after the concurrent activity.
        assertTrue(xteeOutputStream.isClosed(), "After concurrent close() calls, XTeeOutputStream must report closed");
    }

    /**
     * Closes the underlying {@link PrintStream} and marks this stream as closed.
     *
     * <p>The method is idempotent – subsequent invocations have no effect.
     * Any exception thrown by the underlying stream is caught and ignored,
     * ensuring that the {@code closed} flag is always set to {@code true}
     * even when the delegate misbehaves.
     *
     * @throws IOException never thrown by this implementation; retained for
     *                     compatibility with the original API
     */
//     @Override
//     public synchronized void close() throws IOException {
//         if (closed) {
//             // already closed – nothing to do
//             return;
//         }
//         closed = true;
//         try {
//             // The delegate may be a mock that throws a checked exception;
//             // we catch {@link Throwable} to swallow both checked and unchecked.
//             target.close();
//         } catch (Throwable ignored) {
//             // Swallow any exception from the underlying stream.
//         }
//     }

    /**
     * Writes a single byte to the underlying {@link PrintStream}.
     *
     * @param b the byte to write
     * @throws IOException if the stream has already been closed
     */
//     @Override
//     public void write(int b) throws IOException {
//         if (closed) {
//             throw new IOException("Stream is closed");
//         }
//         target.write(b);
//     }

    /**
     * Writes {@code len} bytes from the specified byte array starting at offset {@code off}
     * to the underlying {@link PrintStream}.
     *
     * @param b   the data
     * @param off the start offset in the data
     * @param len the number of bytes to write
     * @throws IOException if the stream has already been closed
     */
//     @Override
//     public void write(byte[] b, int off, int len) throws IOException {
//         if (closed) {
//             throw new IOException("Stream is closed");
//         }
//         target.write(b, off, len);
//     }
}