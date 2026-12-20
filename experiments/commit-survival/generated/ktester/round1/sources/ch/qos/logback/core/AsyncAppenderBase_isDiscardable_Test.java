package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

class AsyncAppenderBase_isDiscardable_Test {

    /**
     * Instance of the class under test that uses the default implementation.
     */
    private AsyncAppenderBase<Integer> defaultAsyncAppender;

    /**
     * Instance of a concrete subclass that overrides {@code isDiscardable}.
     */
    private TestAsyncAppender testAsyncAppender;

    /**
     * Simple concrete subclass used for testing the protected method when it is overridden.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Integer> {

        /**
         * Discard the event if it is an even integer.
         *
         * @param eventObject the logging event (may be {@code null})
         * @return {@code true} for even non‑null integers, {@code false} otherwise
         */
        @Override
        protected boolean isDiscardable(Integer eventObject) {
            if (eventObject == null) {
                return false;
            }
            return eventObject % 2 == 0;
        }
    }

    /**
     * A minimal user‑defined event class used in one of the test cases.
     */
    private static class CustomEvent {

        private final String payload;

        CustomEvent(String payload) {
            this.payload = payload;
        }

        @Override
        public String toString() {
            return "CustomEvent{" + "payload='" + payload + '\'' + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        defaultAsyncAppender = new AsyncAppenderBase<>();
        testAsyncAppender = new TestAsyncAppender();
    }

    /**
     * Supplies the exhaustive list of test cases extracted from the JSON description.
     *
     * <p>Each {@link Arguments} consists of:
     * <ul>
     *   <li>the {@code eventObject} to pass to {@code isDiscardable}</li>
     *   <li>a {@code Consumer<AsyncAppenderBase<Object>>} that mutates the appender
     *       according to the optional configuration parameters of the case (or {@code null}
     *       when no configuration is needed).</li>
     * </ul>
     */
    private static Stream<Arguments> defaultImplementationCases() {
        return Stream.of(// 1. null event, no extra configuration
        Arguments.of(null, null), // 2. regular String event
        Arguments.of("simple string event", null), // 3. arbitrary Object instance
        Arguments.of(new Object(), null), // 4. Integer value 0
        Arguments.of(Integer.valueOf(0), null), // 5. Integer.MAX_VALUE
        Arguments.of(Integer.MAX_VALUE, null), // 6. Exception instance
        Arguments.of(new Exception("test"), null), // 7. Primitive array
        Arguments.of(new int[] { 1, 2, 3, 4, 5 }, null), // 8. Empty collection
        Arguments.of(Collections.emptyList(), null), // 9. Singleton collection
        Arguments.of(Collections.singletonList("elem"), null), // 10. User‑defined event class instance
        Arguments.of(new CustomEvent("payload"), null), // 11. null event with discardingThreshold set to 10
        Arguments.of(null, (Consumer<AsyncAppenderBase<Object>>) a -> a.setDiscardingThreshold(10)), // 12. regular String with neverBlock=true and queueSize=512
        Arguments.of("another string", (Consumer<AsyncAppenderBase<Object>>) a -> {
            a.setNeverBlock(true);
            a.setQueueSize(512);
        }));
    }

    /**
     * The base class implementation should never consider an event discardable.
     */
    @Test
    @DisplayName("Default isDiscardable always returns false")
    void defaultImplementationReturnsFalse() {
        assertFalse(defaultAsyncAppender.isDiscardable(0), "0 should not be discardable");
        assertFalse(defaultAsyncAppender.isDiscardable(1), "1 should not be discardable");
        assertFalse(defaultAsyncAppender.isDiscardable(null), "null should not be discardable");
    }

    /**
     * The overridden implementation discards even numbers and keeps odd numbers.
     */
    @Test
    @DisplayName("Overridden isDiscardable respects custom logic")
    void overriddenImplementationWorks() {
        assertTrue(testAsyncAppender.isDiscardable(2), "2 should be discardable (even)");
        assertFalse(testAsyncAppender.isDiscardable(3), "3 should not be discardable (odd)");
        assertTrue(testAsyncAppender.isDiscardable(0), "0 should be discardable (even)");
        assertFalse(testAsyncAppender.isDiscardable(null), "null should not be discardable");
    }

    /**
     * The base class implementation should never consider an event discardable,
     * regardless of the event type, its content or any configuration that might be
     * changed on the appender.
     *
     * @param eventObject   the object passed to {@code isDiscardable}
     * @param configurator  optional lambda that mutates the appender before the call
     */
    @ParameterizedTest(name = "[{index}] event={0}, config={1}")
    @MethodSource("defaultImplementationCases")
    @DisplayName("Default isDiscardable always returns false for diverse inputs")
    void defaultImplementationReturnsFalseForVariousInputs(Object eventObject, Consumer<AsyncAppenderBase<Object>> configurator) {
        // Use a raw‑type AsyncAppenderBase to be able to pass any kind of object.
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<>();
        // Apply optional configuration (discardingThreshold, neverBlock, queueSize, …)
        if (configurator != null) {
            configurator.accept(appender);
        }
        assertFalse(appender.isDiscardable(eventObject), () -> "Event [" + eventObject + "] should not be discardable");
    }
}
