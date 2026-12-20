package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
class XTeeOutputStream_isClosed_Test {

    @Mock
    private PrintStream // dependency for the constructor
    mockTargetPrintStream;

    // system under test
    private XTeeOutputStream xteeOutputStream;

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
        try {
            doThrow(new IOException("simulated underlying failure")).when(mockTargetPrintStream).close();
        } catch (Exception e) {
            // Mockito's doThrow does not actually throw here; this catch is defensive.
        }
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
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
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
}
