package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class Filter_stop_Test {

    private TestFilter filter;

    /**
     * Simple concrete filter used only for testing the {@code stop()} behaviour.
     */
    private static class TestFilter extends Filter<Object> {

        // store the name set via setName
        private String name;

        @Override
        public FilterReply decide(Object event) {
            // No filtering logic needed for these tests.
            return null;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public boolean isStarted() {
            // The protected field {@code start} is visible because this class is in the same package.
            return this.start;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        @Override
        public void start() {
            // The {@code start} field is package‑private; we can set it directly.
            this.start = true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh filter instance before each test.
        filter = new TestFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        filter = null;
    }

    @Test
    void stopShouldResetStartedFlagWhenFilterWasStarted() {
        // given: a filter that has been started
        filter.start();
        assertTrue(filter.isStarted(), "Precondition: filter should be started");
        // when: stop is invoked
        filter.stop();
        // then: the started flag must be false
        assertFalse(filter.isStarted(), "Filter should not be started after stop()");
    }

    @Test
    void stopShouldLeaveStartedFlagFalseWhenFilterWasNeverStarted() {
        // given: a newly created filter (start flag defaults to false)
        assertFalse(filter.isStarted(), "Precondition: filter should not be started");
        // when: stop is invoked
        filter.stop();
        // then: the started flag remains false
        assertFalse(filter.isStarted(), "Filter should remain not started after stop()");
    }

    @Test
    void stopCanBeCalledMultipleTimesWithoutSideEffects() {
        // given: a filter that has been started and then stopped
        filter.start();
        filter.stop();
        assertFalse(filter.isStarted(), "Filter should be stopped after first stop()");
        // when: stop is called again
        filter.stop();
        // then: the state stays false and no exception is thrown
        assertFalse(filter.isStarted(), "Filter should remain stopped after subsequent stop()");
    }

    /**
     * Group: stop_whenStarted_setsStartedFalse
     *
     * Start the filter, then call {@code stop()}. The filter's {@code isStarted()}
     * should return {@code false}.
     */
    @Test
    void stop_whenStarted_setsStartedFalse() {
        // given
        filter.start();
        assertTrue(filter.isStarted(), "Precondition: filter must be started");
        // when
        filter.stop();
        // then
        assertFalse(filter.isStarted(), "Filter should not be started after stop()");
    }

    /**
     * Group: stop_whenNotStarted_keepsStartedFalse
     *
     * Call {@code stop()} on a filter that has never been started.
     * {@code isStarted()} should remain {@code false}.
     */
    @Test
    void stop_whenNotStarted_keepsStartedFalse() {
        // given: a freshly created filter (start flag defaults to false)
        assertFalse(filter.isStarted(), "Precondition: filter should not be started");
        // when
        filter.stop();
        // then
        assertFalse(filter.isStarted(), "Filter should remain not started after stop()");
    }

    /**
     * Group: stop_preservesName
     *
     * Set the filter name to {@code "myFilter"}, start and stop the filter,
     * then verify {@code getName()} still returns {@code "myFilter"}.
     */
    @Test
    void stop_preservesName() {
        // given
        String expectedName = "myFilter";
        filter.setName(expectedName);
        filter.start();
        assertTrue(filter.isStarted(), "Precondition: filter must be started");
        // when
        filter.stop();
        // then
        assertEquals(expectedName, filter.getName(), "Filter name must be preserved after stop()");
    }

    /**
     * Group: stop_idempotent_multipleCalls
     *
     * Start the filter, call {@code stop()} twice. The second call must not change
     * the state; {@code isStarted()} should stay {@code false}.
     */
    @Test
    void stop_idempotent_multipleCalls() {
        // given
        filter.start();
        filter.stop();
        assertFalse(filter.isStarted(), "Filter should be stopped after first stop()");
        // when
        // second call
        filter.stop();
        // then
        assertFalse(filter.isStarted(), "Filter should remain stopped after subsequent stop()");
    }

    /**
     * Group: stop_allowsRestart
     *
     * Start the filter, stop it, then start it again. After the second start,
     * {@code isStarted()} should return {@code true}, confirming that {@code stop()}
     * does not permanently disable the filter.
     */
    @Test
    void stop_allowsRestart() {
        // given
        filter.start();
        assertTrue(filter.isStarted(), "Precondition: filter must be started");
        filter.stop();
        assertFalse(filter.isStarted(), "Filter must be stopped before restarting");
        // when
        // restart
        filter.start();
        // then
        assertTrue(filter.isStarted(), "Filter should be started again after calling start() post‑stop");
    }
}
