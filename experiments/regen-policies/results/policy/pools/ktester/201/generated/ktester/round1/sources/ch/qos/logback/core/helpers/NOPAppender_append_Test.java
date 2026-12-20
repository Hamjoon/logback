package ch.qos.logback.core.helpers;

import ch.qos.logback.core.AppenderBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NOPAppender_append_Test {

    /**
     * Instance of the class under test.
     */
    private NOPAppender<String> appender;

    /**
     * Called before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh NOPAppender for each test to avoid cross‑test contamination.
        appender = new NOPAppender<>();
        // The base class expects the appender to be started before use.
        appender.start();
    }

    /**
     * Called after each test method.
     */
    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any resources held by the base class.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies the arguments for {@link #append_ShouldDoNothing(Object)}.
     */
    private static Stream<Arguments> provideAppendInputs() {
        return Stream.of(// Regular non‑null String
        Arguments.of("Test string event"), // Null value
        Arguments.of((Object) null), // Integer (different generic type)
        Arguments.of(12345));
    }

    /**
     * Verify that {@code append} does not throw and does not change the
     * internal state of the appender.
     */
//     @Test
//     void append_ShouldDoNothing() {
//         // When / Then
//         Assertions.assertDoesNotThrow(() -> appender.append(eventObject), "append should not throw for input: " + eventObject);
//         // The NOPAppender does not keep any internal collection of events,
//         // so the only observable state is that the appender remains started.
//         Assertions.assertTrue(appender.isStarted(), "Appender should remain started after calling append");
//     }

    /**
     * Verifies that calling {@code append} after the appender has been stopped
     * is still a no‑op and does not raise an {@link IllegalStateException}
     * (or any other exception). The appender is expected to stay stopped.
     */
    @Test
    void append_AfterStop_ShouldDoNothing() {
        // Stop the appender first.
        appender.stop();
        Assertions.assertFalse(appender.isStarted(), "Appender should be stopped before append");
        // Given
        String event = "Event after stop";
        // When / Then
        Assertions.assertDoesNotThrow(() -> appender.append(event), "append should not throw even after the appender has been stopped");
        // The appender must remain stopped.
        Assertions.assertFalse(appender.isStarted(), "Appender should remain stopped after calling append");
    }
}