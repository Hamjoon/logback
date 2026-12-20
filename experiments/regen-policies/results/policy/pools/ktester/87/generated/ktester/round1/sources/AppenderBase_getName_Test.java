package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AppenderBase_getName_Test {

    private TestAppender appender;

    /**
     * Simple concrete implementation of {@link AppenderBase} used only for testing.
     */
    private static class TestAppender extends AppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the name handling logic.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender in case a test started it; this is safe even if it was never started.
        if (appender.isStarted()) {
            appender.stop();
        }
        appender = null;
    }

    /**
     * Provides a collection of name values together with the expected result
     * and a short description for the {@link #getNameAfterSetName(String, String, String)} test.
     */
    private static Stream<Arguments> provideNamesForGetName() {
        return Stream.of(Arguments.of("", "", "Setting an empty string should be reflected unchanged."), Arguments.of("   ", "   ", "Whitespace‑only strings must be returned unchanged."), Arguments.of("ABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZ", "ABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZ", "Very long strings must be returned without truncation."), Arguments.of("日志记录器-😀", "日志记录器-😀", "Unicode characters and emojis must be preserved."), Arguments.of(null, null, "Explicitly setting null must reset the name to null."));
    }

    @Test
    @DisplayName("getName() returns null when no name has been set")
    void getNameReturnsNullWhenUnset() {
        // Given: a freshly created appender with no name assigned.
        // When:
        String name = appender.getName();
        // Then:
        assertNull(name, "Expected getName() to return null when the name has not been set");
    }

    @Test
    @DisplayName("getName() returns the name that was set via setName()")
    void getNameReturnsSetName() {
        // Given:
        String expectedName = "myTestAppender";
        appender.setName(expectedName);
        // When:
        String actualName = appender.getName();
        // Then:
        assertEquals(expectedName, actualName, "getName() should return the name previously set");
    }

    @Test
    @DisplayName("getName() returns the exact same String instance that was set")
    void getNameReturnsSameInstance() {
        // Given:
        String nameInstance = new String("uniqueInstance");
        appender.setName(nameInstance);
        // When:
        String returned = appender.getName();
        // Then:
        assertSame(nameInstance, returned, "getName() should return the same String instance that was set");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideNamesForGetName")
    @DisplayName("getName() after setName() with various edge‑case values")
    void getNameAfterSetName(String nameToSet, String expected, String description) {
        // Given:
        appender.setName(nameToSet);
        // When:
        String actual = appender.getName();
        // Then:
        assertEquals(expected, actual, description);
    }

    @Test
    @DisplayName("getName() is unchanged after start() and stop()")
    void getNameAfterStartStop() {
        // Given:
        String expected = "StartedAppender";
        appender.setName(expected);
        // When: start and stop the appender (the concrete implementation does nothing)
        appender.start();
        appender.stop();
        // Then:
        assertEquals(expected, appender.getName(), "The stored name must survive start/stop lifecycle calls.");
    }

    @Test
    @DisplayName("getName() after concurrent setName() calls")
    void getNameConcurrentModification() throws InterruptedException, ExecutionException {
        // Given:
        final String expected = "ThreadSafeName";
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        Callable<Void> task = () -> {
            // signal readiness
            readyLatch.countDown();
            // wait for the go‑signal
            startLatch.await();
            // each thread sets the same name
            appender.setName(expected);
            return null;
        };
        // Submit tasks
        for (int i = 0; i < threadCount; i++) {
            executor.submit(task);
        }
        // Ensure all threads are ready, then release them simultaneously
        readyLatch.await();
        startLatch.countDown();
        // Shutdown executor and wait for tasks to finish
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in time");
        // When:
        String actual = appender.getName();
        // Then:
        assertEquals(expected, actual, "After concurrent setName() calls the final name must be the last set value (here all equal).");
    }
}
