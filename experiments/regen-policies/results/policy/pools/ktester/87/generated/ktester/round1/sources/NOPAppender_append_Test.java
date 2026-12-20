package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.util.Date;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NOPAppender_append_Test {

    private NOPAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        appender = new NOPAppender<>();
        // Starting the appender puts it into a usable state for the base class logic.
        // The NOPAppender itself does not depend on being started for the append method,
        // but starting/stopping mirrors typical usage patterns.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the appender instance
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        appender = null;
    }

    private static Stream<Object> nonNullEventProvider() {
        return Stream.of(// simple String
        "test message", // arbitrary object type
        new Date());
    }

    @Test
    @DisplayName("append(E) should complete without throwing and leave the appender unchanged")
    void testAppendDoesNothing() {
        // Given
        String event = "test event";
        // When / Then
        assertDoesNotThrow(() -> appender.append(event), "NOPAppender.append should not throw any exception");
        // Verify that the appender's lifecycle state is unchanged
        assertTrue(appender.isStarted(), "NOPAppender should remain started after invoking append");
    }

    /* --------------------------------------------------------------------- *
     * Group: testAppendWithNullEvent
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("doAppend(null) on a started NOPAppender does not throw and leaves it started")
    void testAppendWithNullEvent() {
        // When / Then
        assertDoesNotThrow(() -> appender.doAppend(null), "doAppend(null) must not throw");
        // Lifecycle must stay started
        assertTrue(appender.isStarted(), "Appender should stay started after doAppend(null)");
    }

    /* --------------------------------------------------------------------- *
     * Group: testAppendWithNonNullEvent
     * --------------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: doAppend({0}) on started appender")
//     @MethodSource("nonNullEventProvider")
//     @DisplayName("doAppend(non‑null) on a started NOPAppender does nothing and does not throw")
//     void testAppendWithNonNullEvent(Object event) {
//         // When / Then
//         assertDoesNotThrow(() -> appender.doAppend(event), "doAppend with a non‑null event must not throw");
//         // Verify lifecycle unchanged
//         assertTrue(appender.isStarted(), "Appender should remain started after doAppend");
//     }

    /* --------------------------------------------------------------------- *
     * Group: testDoAppendWhenNotStarted
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("doAppend on a NOT‑started NOPAppender does not invoke append and throws no exception")
//     void testDoAppendWhenNotStarted() {
//         // Create a spy so we can verify whether the protected append method is called.
//         NOPAppender<Object> rawAppender = new NOPAppender<>();
//         @SuppressWarnings("unchecked")
//         NOPAppender<Object> spyAppender = Mockito.spy(rawAppender);
//         // Do NOT start the appender – it stays in the stopped state.
//         // When: call doAppend while the appender is stopped
//         assertDoesNotThrow(() -> spyAppender.doAppend(new Object()), "doAppend on a stopped appender must not throw");
//         // Then: verify that the protected append method was never invoked
//         verify(spyAppender, never()).append(any());
//         // Also verify that the lifecycle flag is still false
//         assertFalse(spyAppender.isStarted(), "Appender should remain stopped after doAppend");
//     }

    /* --------------------------------------------------------------------- *
     * Group: testStartStopLifecycle
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("start() sets started flag; stop() clears it")
    void testStartStopLifecycle() {
        // The @BeforeEach already called start(), verify it
        assertTrue(appender.isStarted(), "Appender should be started after setup");
        // Stop and verify flag cleared
        appender.stop();
        assertFalse(appender.isStarted(), "Appender should be stopped after stop()");
    }

    @Test
    @DisplayName("doAppend(null) on a stopped NOPAppender is a no‑op and does not throw")
    void testDoAppendOnStoppedAppender() {
        // Arrange: stop the appender
        appender.stop();
        assertFalse(appender.isStarted(), "Precondition: appender must be stopped");
        // Act / Assert
        assertDoesNotThrow(() -> appender.doAppend(null), "doAppend(null) on a stopped appender must not throw");
        // No change in state expected
        assertFalse(appender.isStarted(), "Appender should remain stopped after doAppend(null)");
    }
}