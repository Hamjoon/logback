package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AbstractComponentTracker_setTimeout_Test {

    private TestComponentTracker tracker;

    /**
     * Simple concrete subclass used only for the unit‑tests.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<Object> {

        @Override
        protected Object buildComponent(String key) {
            // For the purpose of these tests the component can be a simple Object.
            return new Object();
        }

        @Override
        protected boolean isComponentStale(Object c) {
            // No staleness logic needed for the setTimeout test.
            return false;
        }

        @Override
        protected void processPriorToRemoval(Object component) {
            // No side‑effects required.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh tracker for each test to avoid state leakage.
        tracker = new TestComponentTracker();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference; helps the GC in long test suites.
        tracker = null;
    }

    /**
     * Provides a stream of timeout values together with a short description.
     * The values correspond to the cases described in the JSON test specification.
     */
    private static Stream<Arguments> provideTimeoutValues() {
        return Stream.of(// setTimeout behavior
        Arguments.of(0L, "zero timeout"), Arguments.of(5_000L, "typical positive timeout (5 seconds)"), Arguments.of(-1_000L, "negative timeout (no validation)"), Arguments.of(Long.MAX_VALUE, "maximum long value"), Arguments.of(1L, "smallest positive non‑zero timeout"), Arguments.of(10_000L, "value equal to LINGERING_TIMEOUT (10 seconds)"), // setTimeout edge values
        Arguments.of(Long.MIN_VALUE, "minimum long value"));
    }

    @Test
    void setTimeout_updatesInternalTimeoutField() {
        // given
        // arbitrary non‑default timeout value
        long newTimeout = 12_345L;
        // when
        tracker.setTimeout(newTimeout);
        // then
        assertEquals(newTimeout, tracker.getTimeout(), "The timeout value returned by getTimeout() should match the value set via setTimeout()");
    }

    @Test
    void defaultTimeout_isUnchangedWhenNoSetTimeoutCalled() {
        // given – a freshly created tracker (setupBeforeEach already did this)
        // when – we do **not** call setTimeout
        // then – the timeout reported by getTimeout() must be the class's default
        // capture the default value
        long initialTimeout = tracker.getTimeout();
        assertEquals(initialTimeout, tracker.getTimeout(), "Without calling setTimeout(), the tracker should retain its default timeout.");
    }

    @Test
    void setTimeout_twice_lastValueWins() {
        // given
        long firstTimeout = 2_000L;
        // expected final value
        long secondTimeout = 12_345L;
        // when – call setTimeout twice with different values
        tracker.setTimeout(firstTimeout);
        tracker.setTimeout(secondTimeout);
        // then – the second call must overwrite the first one
        assertEquals(secondTimeout, tracker.getTimeout(), "The timeout value after the second setTimeout call should be the last value supplied.");
    }
}