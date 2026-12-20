package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.filter.Filter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import ch.qos.logback.core.spi.FilterReply;

@ExtendWith(MockitoExtension.class)
class UnsynchronizedAppenderBase_stop_Test {

    private TestAppender appender;

    /**
     * A tiny concrete implementation of {@link UnsynchronizedAppenderBase} used only for testing.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op – this appender does not actually write anything.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender in case a test forgets to do so.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        appender = null;
    }

    @Test
    @DisplayName("stop() sets started flag to false when appender was started")
    void stopClearsStartedFlagWhenStarted() {
        // given: an appender that has been started
        appender.start();
        assertTrue(appender.isStarted(), "Pre‑condition: appender should be started");
        // when: stop() is invoked
        appender.stop();
        // then: the started flag must be false
        assertFalse(appender.isStarted(), "Appender should not be started after stop()");
    }

    @Test
    @DisplayName("stop() leaves started flag false when appender was not started")
    void stopIsIdempotentWhenAlreadyStopped() {
        // given: an appender that has never been started
        assertFalse(appender.isStarted(), "Pre‑condition: appender should not be started");
        // when: stop() is invoked
        appender.stop();
        // then: the started flag remains false and no exception is thrown
        assertFalse(appender.isStarted(), "Appender should remain not started after stop()");
    }

    @Test
    @DisplayName("stop() is idempotent – multiple consecutive calls keep started flag false")
    void stopMultipleCallsRemainIdempotent() {
        // given: an appender that has never been started
        assertFalse(appender.isStarted());
        // when: stop() is called several times
        appender.stop();
        // second call
        appender.stop();
        // third call
        appender.stop();
        // then: the flag is still false and no exception occurs
        assertFalse(appender.isStarted(), "Started flag must stay false after repeated stop() calls");
    }

    @Test
    @DisplayName("stop() invoked from a different thread observes the volatile started flag")
    void stopFromAnotherThreadSeesVisibility() throws Exception {
        // given: start the appender in thread A
        CountDownLatch startLatch = new CountDownLatch(1);
        Thread starter = new Thread(() -> {
            appender.start();
            // signal that start() has completed
            startLatch.countDown();
        });
        starter.start();
        assertTrue(startLatch.await(1, TimeUnit.SECONDS), "Starter thread did not finish in time");
        assertTrue(appender.isStarted(), "Appender should be started after thread A");
        // when: stop() is executed in thread B
        CountDownLatch stopLatch = new CountDownLatch(1);
        Thread stopper = new Thread(() -> {
            appender.stop();
            // signal that stop() has completed
            stopLatch.countDown();
        });
        stopper.start();
        assertTrue(stopLatch.await(1, TimeUnit.SECONDS), "Stopper thread did not finish in time");
        // then: the volatile field guarantees visibility – started must be false
        assertFalse(appender.isStarted(), "Appender should be stopped after stop() from another thread");
    }

    @Test
    @DisplayName("stop() does not modify the appender's name")
    void stopDoesNotChangeName() {
        // given: set a name before any lifecycle operation
        String expectedName = "TestAppender-42";
        appender.setName(expectedName);
        assertEquals(expectedName, appender.getName());
        // start and then stop the appender
        appender.start();
        appender.stop();
        // then: name must remain unchanged
        assertEquals(expectedName, appender.getName(), "Appender name should be preserved after stop()");
    }

    @Test
    @DisplayName("stop() does not clear filters attached before stop")
    void stopDoesNotClearAttachedFilters() {
        // given: a simple filter (could be a mock or an anonymous subclass)
        Filter<String> filter = new Filter<String>() {

            @Override
            public FilterReply decide(String event) {
                return FilterReply.NEUTRAL;
            }
        };
        appender.addFilter(filter);
        List<Filter<String>> beforeStop = appender.getCopyOfAttachedFiltersList();
        assertTrue(beforeStop.contains(filter), "Pre‑condition: filter must be attached before stop()");
        // start and stop the appender
        appender.start();
        appender.stop();
        // then: the filter list should still contain the previously added filter
        List<Filter<String>> afterStop = appender.getCopyOfAttachedFiltersList();
        assertTrue(afterStop.contains(filter), "Filter added before stop() must still be present after stop()");
    }
}