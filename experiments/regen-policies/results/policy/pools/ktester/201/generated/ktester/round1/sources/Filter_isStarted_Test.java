package ch.qos.logback.core.filter;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Filter_isStarted_Test {

    /**
     * Instance of a concrete {@link Filter} used for the tests.
     */
    private TestFilter filter;

    /**
     * Simple concrete subclass of {@link Filter} for testing purposes.
     */
    private static class TestFilter extends Filter<Object> {

        @Override
        public FilterReply decide(Object event) {
            // No filtering logic needed for the lifecycle tests.
            return FilterReply.NEUTRAL;
        }

        @Override
        public String getName() {
            return null;
        }

        @Override
        public void setName(String name) {
            // No-op for the test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh filter instance before each test.
        filter = new TestFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly necessary.
        filter = null;
    }

    @Test
    void isStarted_ShouldReturnFalse_ByDefault() {
        // given – a newly created filter (setup in @BeforeEach)
        // when
        boolean started = filter.isStarted();
        // then
        assertFalse(started, "A freshly instantiated filter must not be started");
    }

    @Test
    void isStarted_ShouldReturnTrue_AfterStart() {
        // given
        filter.start();
        // when
        boolean started = filter.isStarted();
        // then
        assertTrue(started, "Filter should report started after invoking start()");
    }

    @Test
    void isStarted_ShouldReturnFalse_AfterStop() {
        // given
        filter.start();
        filter.stop();
        // when
        boolean started = filter.isStarted();
        // then
        assertFalse(started, "Filter should report not started after invoking stop()");
    }

    @Test
    @DisplayName("Filter.isStarted() after stop without prior start → false")
    void isStarted_ShouldReturnFalse_AfterStopWithoutStart() {
        // given
        // stop on a never‑started filter
        filter.stop();
        // when
        boolean started = filter.isStarted();
        // then
        assertFalse(started, "Invoking stop() on a freshly created filter must leave it not started");
    }

    @Test
    @DisplayName("Filter.isStarted() after start then stop → false")
    void isStarted_ShouldReturnFalse_AfterStartThenStop() {
        // given
        filter.start();
        filter.stop();
        // when
        boolean started = filter.isStarted();
        // then
        assertFalse(started, "A filter that is started and then stopped should report not started");
    }

    @ParameterizedTest(name = "Calling start() {0} times should keep isStarted() true")
    @CsvSource({ // single start – baseline
    "1", // double start
    "2", // many starts
    "5" })
    @DisplayName("Filter.isStarted() after multiple start calls → true")
    void isStarted_ShouldReturnTrue_AfterMultipleStarts(int startCalls) {
        // given – invoke start() repeatedly
        for (int i = 0; i < startCalls; i++) {
            filter.start();
        }
        // when
        boolean started = filter.isStarted();
        // then
        assertTrue(started, "Calling start() repeatedly must keep the filter in the started state");
    }

    @Test
    @DisplayName("Filter.isStarted() after stop then start → true")
    void isStarted_ShouldReturnTrue_AfterStopThenStart() {
        // given
        // ensure we are in a stopped state first
        filter.stop();
        // now start again
        filter.start();
        // when
        boolean started = filter.isStarted();
        // then
        assertTrue(started, "A filter that is stopped and subsequently started must report started");
    }
}