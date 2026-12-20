package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NPEAppender_append_Test {

    private NPEAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate a fresh appender before each test
        appender = new NPEAppender<>();
        // AppenderBase requires start() before use; it does not affect the behaviour
        // of the overridden append method, but we start it to keep the lifecycle correct.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any internal resources (if any)
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies a mixed collection of event objects (null, String, Integer, generic Object)
     * to the parameterized test above.
     *
     * @return stream of arguments for the test
     */
    private static Stream<Arguments> provideEventsThatThrowNPE() {
        return Stream.of(Arguments.of(null, "null event"), Arguments.of("simple string event", "non‑null String event"), Arguments.of(123, "Integer event"), Arguments.of(new Object(), "generic Object event"));
    }

//     @Test
//     @DisplayName("append(E) should always throw NullPointerException")
//     void testAppendAlwaysThrowsNPE() {
//         // When / Then
//         assertThrows(NullPointerException.class, () -> appender.doAppend(event), "Expected NullPointerException for event: " + description);
//     }

    /**
     * Verifies that when the appender is stopped, {@code doAppend} does **not**
     * invoke the overridden {@code append} method and therefore does not throw
     * a {@link NullPointerException}.
     *
     * The test covers both a non‑null and a {@code null} event to show that the
     * guard in {@link ch.qos.logback.core.AppenderBase#doAppend(Object)} works
     * irrespective of the event value.
     */
    @Test
    @DisplayName("doAppend on a stopped NPEAppender must not throw")
    void testDoAppendWhenStoppedDoesNotThrow() {
        // Stop the appender – this should prevent the call to append(...)
        appender.stop();
        // Non‑null event – should be ignored without exception
        assertDoesNotThrow(() -> appender.doAppend("event after stop"), "doAppend should not throw when appender is stopped (non‑null event)");
        // Null event – also should be ignored without exception
        assertDoesNotThrow(() -> appender.doAppend(null), "doAppend should not throw when appender is stopped (null event)");
    }
}