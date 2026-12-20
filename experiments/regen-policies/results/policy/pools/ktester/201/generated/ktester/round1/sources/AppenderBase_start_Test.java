package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.concurrent.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppenderBase_start_Test {

    private TestAppender<String> appender;

    /**
     * Simple concrete subclass used only for testing the {@code start()} method.
     */
    private static class TestAppender<E> extends AppenderBase<E> {

        @Override
        protected void append(E eventObject) {
            // No‑op: this method is not exercised in the current tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new TestAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to leave it in a clean state.
        if (appender.isStarted()) {
            appender.stop();
        }
        appender = null;
    }

    @Test
    @DisplayName("start() should set started flag to true")
    void startSetsStartedFlag() {
        // Given: a freshly created appender (started == false by default)
        assertFalse(appender.isStarted(), "Appender should not be started before invoking start()");
        // When: start() is called
        appender.start();
        // Then: the started flag must be true
        assertTrue(appender.isStarted(), "Appender should be started after invoking start()");
    }

    @Test
    @DisplayName("start() is idempotent – repeated calls keep started flag true")
    void startIsIdempotent() {
        // Given: the appender has already been started
        appender.start();
        assertTrue(appender.isStarted(), "Precondition failed: appender should be started");
        // When: start() is called again
        appender.start();
        // Then: the started flag remains true and no exception is thrown
        assertTrue(appender.isStarted(), "Appender should remain started after a second start() call");
    }

    @Test
    @DisplayName("start() after stop() should set started flag to true")
    void startAfterStop() {
        // Given: the appender has been stopped (started == false)
        // bring it to started state first
        appender.start();
        // now stop it
        appender.stop();
        assertFalse(appender.isStarted(), "Appender should be stopped before invoking start() again");
        // When: start() is invoked after stop()
        appender.start();
        // Then: the appender must be started again
        assertTrue(appender.isStarted(), "Appender should be started after invoking start() post‑stop");
    }

    @Test
    @DisplayName("concurrent start() calls should leave started flag true without exceptions")
    void concurrentStartCalls() throws InterruptedException, ExecutionException {
        // Given: a fresh appender (started == false)
        assertFalse(appender.isStarted());
        // When: start() is called from many threads concurrently
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        Callable<Void> task = () -> {
            appender.start();
            return null;
        };
        List<Future<Void>> futures = executor.invokeAll(java.util.Collections.nCopies(threadCount, task));
        // Ensure all tasks completed without throwing
        for (Future<Void> f : futures) {
            // will re‑throw any exception from the task
            f.get();
        }
        executor.shutdownNow();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in time");
        // Then: the started flag must be true and no IllegalStateException (or any other) was observed
        assertTrue(appender.isStarted(), "Appender should be started after concurrent invocations of start()");
    }

    @Test
    @DisplayName("start() does not modify name or attached filters")
    void startDoesNotAlterNameOrFilters(@Mock Filter<String> mockFilter) {
        // Given: an appender with a specific name and a filter attached
        String expectedName = "myTestAppender";
        appender.setName(expectedName);
        appender.addFilter(mockFilter);
        List<Filter<String>> beforeFilters = appender.getCopyOfAttachedFiltersList();
        assertEquals(expectedName, appender.getName(), "Precondition: name should be set");
        assertEquals(1, beforeFilters.size(), "Precondition: one filter should be attached");
        // When: start() is called
        appender.start();
        // Then: name and filter list must stay exactly the same
        assertEquals(expectedName, appender.getName(), "Appender name must remain unchanged after start()");
        List<Filter<String>> afterFilters = appender.getCopyOfAttachedFiltersList();
        assertEquals(beforeFilters, afterFilters, "Attached filters must remain unchanged after start()");
        assertTrue(appender.isStarted(), "Appender should be started after start()");
    }
}
