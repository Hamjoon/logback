package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Filter_stop_Test {

    private TestFilter filter;

    /**
     * Simple concrete subclass of {@link Filter} used for testing.
     */
    private static class TestFilter extends Filter<Object> {

        private String name;

        @Override
        public FilterReply decide(Object event) {
            // No filtering logic needed for this test.
            return FilterReply.NEUTRAL;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public boolean isStarted() {
            // The protected/package‑private field {@code start} is visible here
            // because the test class resides in the same package.
            return this.start;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        @Override
        public void start() {
            // Mimic the normal start behaviour by setting the flag.
            this.start = true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        filter = new TestFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        filter = null;
    }

    /**
     * Supplies boolean values indicating whether the filter should be started
     * before invoking {@code stop()}.
     */
    private static Stream<Boolean> startedFlagProvider() {
        return Stream.of(true, false);
    }

    @Test
    void stopShouldResetStartedFlag() {
        // given: filter has been started
        filter.start();
        assertTrue(filter.isStarted(), "Filter should be started after start()");
        // when: stop is invoked
        filter.stop();
        // then: the started flag must be false
        assertFalse(filter.isStarted(), "Filter should not be started after stop()");
    }

    /**
     * Parameterized test that checks the state of the flag after {@code stop()}
     * for both started and not‑started scenarios.
     *
     * @param initiallyStarted whether the filter should be started before calling {@code stop()}
     */
    @ParameterizedTest
    @MethodSource("startedFlagProvider")
    void stopShouldResultInNotStartedRegardlessOfInitialState(boolean initiallyStarted) {
        // given: optionally start the filter
        if (initiallyStarted) {
            filter.start();
            assertTrue(filter.isStarted(), "Pre‑condition: filter must be started");
        } else {
            assertFalse(filter.isStarted(), "Pre‑condition: filter must not be started");
        }
        // when: stop is invoked
        filter.stop();
        // then: the started flag must be false irrespective of the initial condition
        assertFalse(filter.isStarted(), "After stop(), filter must not be started regardless of initial state");
    }

    /**
     * Ensures that calling {@code stop()} multiple times does not toggle the flag
     * back to {@code true} – the method must be idempotent.
     */
    @Test
    void stopIsIdempotent() {
        // given: filter is started
        filter.start();
        assertTrue(filter.isStarted(), "Filter should be started before first stop()");
        // when: stop is called twice
        filter.stop();
        // second invocation should have no side‑effects
        filter.stop();
        // then: the flag stays false
        assertFalse(filter.isStarted(), "Filter should remain not started after multiple stop() invocations");
    }
}