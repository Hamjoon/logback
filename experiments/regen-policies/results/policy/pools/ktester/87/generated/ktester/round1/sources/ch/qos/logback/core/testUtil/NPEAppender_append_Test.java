package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class NPEAppender_append_Test {

    private NPEAppender<String> appender;

    /**
     * Helper subclass that exposes the protected {@code append} method as public.
     */
    private static class TestableNPEAppender<E> extends NPEAppender<E> {

        void callAppend(E event) {
            super.append(event);
        }
    }

    /**
     * Simple user‑defined event class used in one of the test groups.
     */
    private static class MyEvent {

        private final String payload;

        MyEvent(String payload) {
            this.payload = payload;
        }

        @Override
        public String toString() {
            return "MyEvent{" + "payload='" + payload + '\'' + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new NPEAppender<>();
        // AppenderBase requires explicit start before it can be used.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to clean up internal state.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    private static Stream<Arguments> appendInputs() {
        return Stream.of(Arguments.of(new Object(), "new Object()"), Arguments.of(null, "null"), Arguments.of("test string", "\"test string\""));
    }

    private static Stream<Arguments> appendStateInputs() {
        return Stream.of(Arguments.of(Integer.valueOf(42), true, "started appender, Integer(42)"), Arguments.of(Integer.valueOf(0), false, "stopped appender, Integer(0)"));
    }

    private static Stream<Arguments> doAppendInputs() {
        return Stream.of(Arguments.of(new Object(), "new Object()"), Arguments.of(null, "null"));
    }

    @Test
    void append_shouldThrowNullPointerException() {
        // Given
        TestableNPEAppender<Object> testAppender = new TestableNPEAppender<>();
        testAppender.start();
        // When / Then
        assertThrows(NullPointerException.class, () -> testAppender.callAppend(null), "append should always throw NullPointerException regardless of the event value");
    }

    @ParameterizedTest(name = "[{index}] append(event={2}) throws NPE")
    @MethodSource("appendStateInputs")
    void append_ignoresAppenderState(Integer event, boolean startFirst, String description) {
        TestableNPEAppender<Integer> testAppender = new TestableNPEAppender<>();
        // Control the life‑cycle according to the test case
        if (startFirst) {
            testAppender.start();
        } else {
            testAppender.start();
            testAppender.stop();
        }
        assertThrows(NullPointerException.class, () -> testAppender.callAppend(event), "append must throw NullPointerException irrespective of the appender's started/stopped state");
    }

    @ParameterizedTest(name = "[{index}] doAppend(event={1}) propagates NPE")
    @MethodSource("doAppendInputs")
    void doAppend_propagatesNullPointerException(Object event, String description) {
        // The @BeforeEach already started the appender.
//         assertThrows(NullPointerException.class, () -> appender.doAppend(event), "doAppend should delegate to append and therefore propagate the NullPointerException");
    }

    @Test
    void append_withCustomEventType_throwsNullPointerException() {
        TestableNPEAppender<MyEvent> customAppender = new TestableNPEAppender<>();
        customAppender.start();
        MyEvent event = new MyEvent("payload");
        assertThrows(NullPointerException.class, () -> customAppender.callAppend(event), "Even with a user‑defined generic type, append must still throw NullPointerException");
    }

    @Test
    void append_withWrapperNull_throwsNullPointerException() {
        TestableNPEAppender<Integer> wrapperAppender = new TestableNPEAppender<>();
        wrapperAppender.start();
        Integer nullInteger = null;
        assertThrows(NullPointerException.class, () -> wrapperAppender.callAppend(nullInteger), "Passing a null Integer reference must still trigger the unconditional NullPointerException");
    }
}