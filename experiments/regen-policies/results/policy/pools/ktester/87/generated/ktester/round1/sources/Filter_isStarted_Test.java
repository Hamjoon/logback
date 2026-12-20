package ch.qos.logback.core.filter;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.FilterReply;

class Filter_isStarted_Test {

    private TestFilter filter;

    /**
     * Simple concrete implementation used only for testing the base class behaviour.
     */
    private static class TestFilter extends Filter<Object> {

        @Override
        public FilterReply decide(Object event) {
            // No filtering logic needed for these tests.
            return FilterReply.NEUTRAL;
        }

        @Override
        public String getName() {
            return "test-filter";
        }

        @Override
        public void setName(String name) {
            // No-op for this test.
        }

        @Override
        public void start() {
            // The base class does not implement start/stop, so we set the flag ourselves.
            this.start = true;
        }

        @Override
        public void stop() {
            this.start = false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        filter = new TestFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no accidental reuse.
        filter = null;
    }

    @Test
    @DisplayName("isStarted() should return false before the filter is started")
    void testIsStartedInitiallyFalse() {
        // given – a newly created filter (setup in @BeforeEach)
        // when
        boolean started = filter.isStarted();
        // then
        assertFalse(started, "Filter should not be started immediately after construction");
    }

    @Test
    @DisplayName("isStarted() should return true after start() is called")
    void testIsStartedAfterStart() {
        // given
        // this sets the protected 'start' flag to true
        filter.start();
        // when
        boolean started = filter.isStarted();
        // then
        assertTrue(started, "Filter should report started after start() is invoked");
    }

    @Test
    @DisplayName("isStarted() should return false after stop() is called")
    void testIsStartedAfterStop() {
        // given
        // first start the filter
        filter.start();
        // then stop it
        filter.stop();
        // when
        boolean started = filter.isStarted();
        // then
        assertFalse(started, "Filter should report not started after stop() is invoked");
    }

    @Test
    @DisplayName("Repeated start calls should keep the filter in started state")
    void testRepeatedStartCalls() {
        // given – call start() twice
        filter.start();
        // second call should be a no‑op regarding the flag
        filter.start();
        // when
        boolean started = filter.isStarted();
        // then
        assertTrue(started, "Calling start() multiple times must leave the filter started");
    }

    @Test
    @DisplayName("Calling stop() without a prior start must leave the filter stopped")
    void testStopWithoutPriorStart() {
        // given – a fresh filter, no start() invoked
        filter.stop();
        // when
        boolean started = filter.isStarted();
        // then
        assertFalse(started, "stop() on a never‑started filter must keep isStarted() false");
    }

    @Test
    @DisplayName("A filter started, stopped, then started again should be started")
    void testStartAfterStop() {
        // given – start → stop → start sequence
        filter.start();
        filter.stop();
        filter.start();
        // when
        boolean started = filter.isStarted();
        // then
        assertTrue(started, "Filter should be started after start‑stop‑start sequence");
    }

    @Test
    @DisplayName("Multiple start/stop cycles ending with stop should result in stopped state")
    void testMultipleStartStopCycles() {
        // given – start → stop → start → stop
        filter.start();
        filter.stop();
        filter.start();
        filter.stop();
        // when
        boolean started = filter.isStarted();
        // then
        assertFalse(started, "After an even number of start/stop cycles the filter must be stopped");
    }
}