package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AppenderBase_start_Test {

    private TestAppender appender;

    /**
     * Simple concrete subclass used only for testing the base behaviour.
     */
    private static class TestAppender extends AppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op – not needed for the start() tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to leave it in a clean state.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Supplies the two name scenarios required by the parameterized test.
     */
    private static Stream<Arguments> nameProvider() {
        return Stream.of(// non‑null name
        Arguments.of("myAppender"), // null name
        Arguments.of((String) null));
    }

    @Test
    @DisplayName("start() should set started flag to true")
    void startSetsStartedFlag() {
        // Given: a newly created appender (started == false by default)
        assertFalse(appender.isStarted(), "Appender should not be started before calling start()");
        // When: start() is invoked
        appender.start();
        // Then: the started flag must be true
        assertTrue(appender.isStarted(), "Appender should be started after calling start()");
    }

    @Test
    @DisplayName("Calling start() multiple times leaves started flag true")
    void startIdempotent() {
        // Given: appender not started
        assertFalse(appender.isStarted());
        // When: start() is called twice
        appender.start();
        // second call should not revert the flag
        appender.start();
        // Then: started flag remains true
        assertTrue(appender.isStarted(), "Appender should stay started after multiple start() calls");
    }

//     @Test
//     @DisplayName("start() does not modify the appender name")
//     void startDoesNotAffectName() {
//         // Given: optionally set a name (null means leave it untouched)
//         if (initialName != null) {
//             appender.setName(initialName);
//         }
//         assertEquals(initialName, appender.getName(), "Pre‑condition: name should be as set before start()");
//         // When: start() is invoked
//         appender.start();
//         // Then: name must stay exactly the same
//         assertEquals(initialName, appender.getName(), "Appender name must remain unchanged after start()");
//     }

    @Test
    @DisplayName("Concurrent start() calls result in started flag true for all threads")
    void startConcurrent() throws InterruptedException {
        // Given: a pool of threads that will all call start()
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                // signal that this thread is ready
                readyLatch.countDown();
                try {
                    // wait for the go‑signal
                    startLatch.await();
                    // invoke the method under test
                    appender.start();
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                } finally {
                    // signal completion
                    doneLatch.countDown();
                }
            });
        }
        // Wait until all threads are ready, then release them simultaneously
        readyLatch.await();
        // let all threads proceed
        startLatch.countDown();
        // wait for all to finish
        doneLatch.await();
        executor.shutdownNow();
        // Then: the volatile flag must be visible as true to the main thread
        assertTrue(appender.isStarted(), "After concurrent start() invocations the appender must be started");
    }

    @Test
    @DisplayName("When name is never set (null), start() must leave it null")
    void startKeepsNullName() {
        // Given: a freshly created appender with no name (getName() returns null)
        assertNull(appender.getName(), "Name should be null before start()");
        // When: start() is invoked
        appender.start();
        // Then: name must still be null
        assertNull(appender.getName(), "Name must remain null after start()");
    }
}