package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@ExtendWith(MockitoExtension.class)
class UnsynchronizedAppenderBase_start_Test {

    private UnsynchronizedAppenderBase<String> appender;

    /**
     * Concrete subclass used for the majority of tests. The {@code append}
     * method is a no‑op because we only need an instantiable class.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op – not relevant for start() tests.
        }
    }

    /**
     * Subclass that overrides {@code start()} to perform an extra side‑effect
     * (incrementing a counter) before delegating to {@code super.start()}.
     */
    private static class OverridingAppender extends UnsynchronizedAppenderBase<String> {

        private int startInvocationCount = 0;

        @Override
        protected void append(String eventObject) {
            // No‑op.
        }

        @Override
        public void start() {
            // extra behaviour
            startInvocationCount++;
            // retain original semantics
            super.start();
        }

        int getStartInvocationCount() {
            return startInvocationCount;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh instance before each test.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup the instance reference.
        appender = null;
    }

    @Test
    void startShouldMarkAppenderAsStarted() {
        // given: a freshly created appender that has not been started yet
        assertFalse(appender.isStarted(), "Appender should not be started initially");
        // when: start() is invoked
        appender.start();
        // then: the started flag must be true
        assertTrue(appender.isStarted(), "Appender should be started after calling start()");
    }

    @Test
    void startIsIdempotent() {
        // given: start the appender once
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started after first start()");
        // when: start() is called again
        appender.start();
        // then: the started flag remains true and no exception is thrown
        assertTrue(appender.isStarted(), "Appender should remain started after a second start()");
    }

    @Test
    void startDoesNotAlterName() {
        // given: set a name before starting
        String expectedName = "myAppender";
        appender.setName(expectedName);
        assertEquals(expectedName, appender.getName(), "Precondition: name should be set correctly");
        // when: start() is invoked
        appender.start();
        // then: the name stays unchanged
        assertEquals(expectedName, appender.getName(), "Name should remain unchanged after start()");
    }

    @Test
    void startAfterStopResetsStartedFlag() {
        // given: the appender has been started and then stopped
        appender.start();
        assertTrue(appender.isStarted(), "Precondition: appender must be started");
        // stop should set started = false
        appender.stop();
        assertFalse(appender.isStarted(), "Precondition: appender must be stopped");
        // when: start() is called again
        appender.start();
        // then: the appender is started again
        assertTrue(appender.isStarted(), "Appender should be started after start() following a stop()");
    }

    @Test
    void startDoesNotModifyAttachedFilters() {
        // given: attach a simple filter
        Filter<String> filter = new Filter<String>() {

            @Override
            public FilterReply decide(String event) {
                return FilterReply.NEUTRAL;
            }
        };
        appender.addFilter(filter);
        List<Filter<String>> before = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, before.size(), "Precondition: exactly one filter should be attached");
        // when: start() is invoked
        appender.start();
        // then: filter collection is unchanged
        List<Filter<String>> after = appender.getCopyOfAttachedFiltersList();
        assertEquals(before, after, "Filter list must remain unchanged after start()");
        assertTrue(appender.isStarted(), "Appender must be started after start()");
    }

    @Test
    void startWorksWhenNameIsNull() {
        // given: name is left null (default)
        assertNull(appender.getName(), "Precondition: name should be null");
        // when: start() is invoked
        appender.start();
        // then: appender is started and name stays null
        assertTrue(appender.isStarted(), "Appender should be started even when name is null");
        assertNull(appender.getName(), "Name should remain null after start()");
    }

    @Test
    void subclassOverridingStartExecutesSuperAndExtraLogic() {
        // given: an appender that overrides start()
        OverridingAppender overridingAppender = new OverridingAppender();
        // when: start() is called
        overridingAppender.start();
        // then: super.start() has set the started flag
        assertTrue(overridingAppender.isStarted(), "Superclass start() must set started flag to true");
        // and the subclass extra behaviour has been executed exactly once
        assertEquals(1, overridingAppender.getStartInvocationCount(), "Subclass should have incremented its counter once");
    }

    @Test
    void concurrentStartCallsLeaveAppenderStarted() throws Exception {
        // given: a fresh appender and a pool of threads
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        // each thread will wait on startLatch, then invoke start()
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                // signal readiness
                readyLatch.countDown();
                try {
                    // wait for the go‑signal
                    startLatch.await();
                    // invoke start concurrently
                    appender.start();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    // signal completion
                    doneLatch.countDown();
                }
            });
        }
        // ensure all threads are ready before releasing them simultaneously
        readyLatch.await();
        // let all threads run start() at (almost) the same time
        startLatch.countDown();
        // wait for all threads to finish
        doneLatch.await();
        executor.shutdownNow();
        // then: the appender must be started and no exceptions should have escaped
        assertTrue(appender.isStarted(), "Appender should be started after concurrent start() calls");
    }
}
