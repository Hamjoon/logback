package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_setTimeout_Test {

    private TestSiftingAppender appender;

    /**
     * A minimal concrete subclass of the abstract {@link SiftingAppenderBase}
     * used only for testing.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        protected void append(Object event) {
            // No‑op for this test
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            return false;
        }

        @Override
        protected long getTimestamp(Object event) {
            return System.currentTimeMillis();
        }

        @Override
        public void start() {
            // No‑op for this test
        }

        @Override
        public void stop() {
            // No‑op for this test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSiftingAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test (good practice, though not strictly needed here).
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies a mixture of positive, zero, negative and null {@link Duration}
     * values for the parameterised test above.
     */
    private static Stream<Arguments> provideDurationsForSetTimeout() {
        return Stream.of(// Positive non‑zero duration (30 seconds)
        Arguments.of(new Duration(30_000L)), // Zero duration
        Arguments.of(new Duration(0L)), // Negative duration (allowed, stored verbatim) (-5 seconds)
        Arguments.of(new Duration(-5_000L)), // Null value (allowed, results in a null field)
        Arguments.of((Duration) null));
    }

    @Test
    void setTimeout_assignsGivenDuration() {
        // given: a specific Duration instance (42 seconds)
        Duration expected = new Duration(42_000L);
        // when: setTimeout is invoked
        appender.setTimeout(expected);
        // then: getTimeout should return the same instance
        Duration actual = appender.getTimeout();
        assertSame(expected, actual, "The timeout set should be the same instance returned by getTimeout()");
        assertEquals(42_000L, actual.getMilliseconds(), "The stored timeout value should match the supplied milliseconds");
    }

    @Test
    void setTimeout_allowsNullValue() {
        // given: null (the API does not forbid it, we just verify behaviour)
        Duration nullDuration = null;
        // when: setTimeout is called with null
        appender.setTimeout(nullDuration);
        // then: getTimeout should return null
        assertNull(appender.getTimeout(), "Timeout should be null after setting a null value");
    }

    /**
     * Verifies that {@code setTimeout} stores the exact {@link Duration}
     * instance that is supplied, regardless of its sign or zero value.
     *
     * @param timeout the duration to set (may be {@code null})
     */
    @ParameterizedTest(name = "[{index}] setTimeout({0})")
    @MethodSource("provideDurationsForSetTimeout")
    void testSetTimeoutUpdatesField(Duration timeout) {
        // when: setTimeout is invoked with the supplied value
        appender.setTimeout(timeout);
        // then: getTimeout should return the same reference (or null)
        Duration actual = appender.getTimeout();
        assertSame(timeout, actual, () -> "Expected getTimeout() to return the same instance that was set");
    }

    /**
     * Confirms that a newly constructed {@link SiftingAppenderBase}
     * instance contains the default timeout defined in {@link AppenderTracker}.
     */
    @Test
    void testDefaultTimeoutBeforeSet() {
        // given: a fresh appender (already created in @BeforeEach)
        // when: we query the timeout without having called setTimeout()
        Duration actual = appender.getTimeout();
        // then: it should equal the constant defined in AppenderTracker
        assertNotNull(actual, "Default timeout should never be null");
        assertEquals(AppenderTracker.DEFAULT_TIMEOUT, actual.getMilliseconds(), "Default timeout should match AppenderTracker.DEFAULT_TIMEOUT");
    }
}
