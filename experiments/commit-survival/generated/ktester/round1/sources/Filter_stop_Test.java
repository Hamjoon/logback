package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Filter_stop_Test {

    private Filter<String> filter;

    /**
     * Simple concrete implementation of the abstract Filter class for testing purposes.
     */
    private static class DummyFilter extends Filter<String> {

        @Override
        public FilterReply decide(String event) {
            // For the purpose of these tests the decision does not matter.
            return FilterReply.NEUTRAL;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        filter = new DummyFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        filter = null;
    }

    @Test
    void stopShouldResetStartedFlag() {
        // given: the filter is started
        filter.start();
        assertTrue(filter.isStarted(), "Filter should be started after calling start()");
        // when: stop() is invoked
        filter.stop();
        // then: the started flag must be false
        assertFalse(filter.isStarted(), "Filter should not be started after calling stop()");
    }

    @Test
    @DisplayName("Calling stop() on a newly created Filter leaves isStarted() false")
    void stopOnNeverStartedFilter() {
        // No start() call -> the flag should already be false
        assertFalse(filter.isStarted(), "Filter should initially be not started");
        // invoke stop()
        filter.stop();
        assertFalse(filter.isStarted(), "Calling stop() on a never‑started filter must keep isStarted() false");
    }

    @Test
    @DisplayName("Calling stop() multiple times after start keeps isStarted() false")
    void multipleStopsAfterStart() {
        filter.start();
        assertTrue(filter.isStarted());
        // call stop() twice
        filter.stop();
        assertFalse(filter.isStarted(), "First stop() must set isStarted() to false");
        // second call – should be harmless
        filter.stop();
        assertFalse(filter.isStarted(), "Second stop() must leave isStarted() false");
    }

    @Test
    @DisplayName("Calling stop() repeatedly on a never‑started filter is harmless")
    void repeatedStopsWithoutStart() {
        for (int i = 0; i < 5; i++) {
            filter.stop();
            assertFalse(filter.isStarted(), "After stop #" + (i + 1) + " filter must still be not started");
        }
    }

    @Test
    @DisplayName("stop() does not modify the filter name")
    void stopDoesNotAffectName() {
        // default name is null
        assertNull(filter.getName(), "Default name should be null");
        filter.stop();
        assertNull(filter.getName(), "stop() must not create or change the name (still null)");
        // set a name, stop, then rename – stop must not interfere
        filter.setName("temp");
        assertEquals("temp", filter.getName(), "Name should be 'temp' before stop()");
        filter.stop();
        assertEquals("temp", filter.getName(), "stop() must not change existing name");
        filter.setName("newName");
        assertEquals("newName", filter.getName(), "Name should be updatable after stop()");
    }

    @Test
    @DisplayName("Filter can be started again after a stop")
    void restartAfterStop() {
        filter.start();
        assertTrue(filter.isStarted(), "First start() should set flag true");
        filter.stop();
        assertFalse(filter.isStarted(), "After stop() flag must be false");
        filter.start();
        assertTrue(filter.isStarted(), "Second start() must set flag true again");
    }

    @Test
    @DisplayName("Multiple start/stop cycles leave filter in correct final state")
    void multipleStartStopCycles() {
        // start → stop → start → stop → stop
        filter.start();
        assertTrue(filter.isStarted());
        filter.stop();
        assertFalse(filter.isStarted());
        filter.start();
        assertTrue(filter.isStarted());
        filter.stop();
        assertFalse(filter.isStarted());
        // extra stop – should stay false
        filter.stop();
        assertFalse(filter.isStarted(), "After the final stop() filter must remain not started");
    }

    @Test
    @DisplayName("Concurrent stop() invocations leave the filter not started")
    void concurrentStopsLeaveNotStarted() throws Exception {
        filter.start();
        assertTrue(filter.isStarted(), "Precondition: filter must be started");
        int threadCount = 2;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        // each thread will wait on startLatch, then call stop()
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                // signal ready
                readyLatch.countDown();
                try {
                    // wait for the go‑signal
                    startLatch.await();
                } catch (InterruptedException ignored) {
                }
                // the method under test
                filter.stop();
                // signal completion
                doneLatch.countDown();
            });
        }
        // ensure both threads are ready
        readyLatch.await();
        // release them simultaneously
        startLatch.countDown();
        // wait for both to finish
        doneLatch.await();
        executor.shutdownNow();
        assertFalse(filter.isStarted(), "After concurrent stop() calls the filter must report not started");
    }
}