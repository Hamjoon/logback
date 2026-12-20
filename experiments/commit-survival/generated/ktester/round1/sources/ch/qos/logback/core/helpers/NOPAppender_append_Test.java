package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NOPAppender_append_Test {

    /**
     * Instance of the class under test.
     */
    private NOPAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh NOPAppender for each test.
        appender = new NOPAppender<>();
        // Starting the appender mimics a typical lifecycle; the NOP implementation
        // does not depend on this, but we verify that the started flag is preserved.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean‑up the instance – not strictly required but keeps the test tidy.
        if (appender != null) {
            appender.stop();
            appender = null;
        }
    }

    /**
     * Supplies a variety of event objects to the {@code append} method.
     *
     * <p>Each argument consists of:
     * <ul>
     *   <li>the event object to pass to {@code append}</li>
     *   <li>a human‑readable description used only for test readability</li>
     * </ul>
     * </p>
     */
    private static Stream<Arguments> appendEventProvider() {
        return Stream.of(Arguments.of(null, "null event"), Arguments.of("Test event string", "regular String event"), Arguments.of(new Object(), "generic Object event"), Arguments.of(new RuntimeException("dummy"), "Throwable event"), Arguments.of("Another event", "String event after appender has been started"));
    }

    @Test
    void append_withNonNullEvent_doesNotThrow() {
        assertDoesNotThrow(() -> appender.append("sample event"));
    }

    @Test
    void append_withNullEvent_doesNotThrow() {
        assertDoesNotThrow(() -> appender.append(null));
    }

    @Test
    void append_whenAppenderNotStarted_doesNotThrow() {
        // Put the appender into a stopped state.
        appender.stop();
        assertFalse(appender.isStarted(), "Pre‑condition: appender should be stopped");
        // Append should still be a no‑op and must not throw.
        assertDoesNotThrow(() -> appender.append("event while stopped"));
        // Verify that the stopped state is still true after the call.
        assertFalse(appender.isStarted(), "Appender state should remain stopped after append");
    }

    /**
     * Verifies that {@code append} never throws, irrespective of the supplied event,
     * and that the appender's started state remains unchanged after the call.
     *
     * @param event       the event object to be passed to {@code append}
     * @param description a short description of the test case (used only for readability)
     */
//     @ParameterizedTest(name = "[{index}] append with {1}")
//     @MethodSource("appendEventProvider")
//     void append_variousInputs_doesNotThrow(Object event, String description) {
//         // Capture the lifecycle state before invoking append.
//         boolean startedBefore = appender.isStarted();
//         // The method under test must not throw any exception.
//         assertDoesNotThrow(() -> appender.append(event), () -> "append threw an exception for case: " + description);
//         // The lifecycle state must be unchanged – NOPAppender does not modify its own state.
//         assertEquals(startedBefore, appender.isStarted(), () -> "Appender started state changed after append for case: " + description);
//     }
}