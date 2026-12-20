package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.OutputStream;
import java.util.stream.Stream;
import ch.qos.logback.core.encoder.Encoder;
// static import for mock()
import static org.mockito.Mockito.mock;

class OutputStreamAppender_setImmediateFlush_Test {

    private OutputStreamAppender<Object> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        appender = new OutputStreamAppender<>();
        // The appender needs a context to be started without errors,
        // but for testing the setter/getter we do not need to start it.
        appender.setContext(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test in case it was started
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        appender = null;
    }

    /**
     * Provides arguments for the {@code toggleTransitions} test.
     * Each element is an array:
     *   - first element: sequence of boolean values to pass to setImmediateFlush
     *   - second element: the expected value after the whole sequence
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> toggleTransitionsProvider() {
        return Stream.of(// false -> true
        org.junit.jupiter.params.provider.Arguments.of(new boolean[] { false, true }, true), // true -> false
        org.junit.jupiter.params.provider.Arguments.of(new boolean[] { true, false }, false));
    }

    /**
     * Provides arguments for tests that involve start/stop lifecycle.
     * Each argument consists of:
     *   - when to call {@code setImmediateFlush} (BEFORE_START, AFTER_START, AFTER_STOP)
     *   - value to set
     *   - expected final value
     */
//     private static Stream<org.junit.jupiter.params.provider.Arguments> lifecycleProvider() {
//         return Stream.of(// Set before start, then start: value should stay false
//         org.junit.jupiter.params.provider.Arguments.of(LifecycleMoment.BEFORE_START, false, false), // Set after start: value should be true
//         org.junit.jupiter.params.provider.Arguments.of(LifecycleMoment.AFTER_START, true, true), // Set after stop: value should be false and no exception should be thrown
//         org.junit.jupiter.params.provider.Arguments.of(LifecycleMoment.AFTER_STOP, false, false));
//     }

    @Test
    void defaultImmediateFlushIsTrue() {
        // By default the flag should be true as defined in the class
        assertTrue(appender.isImmediateFlush(), "The default value of immediateFlush should be true");
    }

    @Test
    void setImmediateFlushToFalse() {
        // Exercise the method under test
        appender.setImmediateFlush(false);
        // Verify the state change via the public getter
        assertFalse(appender.isImmediateFlush(), "After setting immediateFlush to false, isImmediateFlush() should return false");
    }

    @Test
    void setImmediateFlushToTrue() {
        // Change the flag to false first to ensure the setter really updates it
        appender.setImmediateFlush(false);
        assertFalse(appender.isImmediateFlush(), "Pre‑condition check: immediateFlush should be false after the first set");
        // Now set it back to true
        appender.setImmediateFlush(true);
        assertTrue(appender.isImmediateFlush(), "After setting immediateFlush to true, isImmediateFlush() should return true");
    }

    @Test
    void setImmediateFlushDoesNotAffectOtherBehaviour() {
        // This test ensures that calling the setter does not throw or alter unrelated state.
        // We simply start and stop the appender after changing the flag.
        // Provide minimal mocks so start succeeds.
        Encoder<Object> mockEncoder = mock(Encoder.class);
        OutputStream mockOut = mock(OutputStream.class);
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(mockOut);
        appender.setImmediateFlush(false);
        assertDoesNotThrow(() -> {
            appender.start();
            appender.stop();
        }, "Setting immediateFlush should not cause start/stop to throw exceptions");
    }

    @ParameterizedTest(name = "Toggle sequence {0} results in {1}")
    @MethodSource("toggleTransitionsProvider")
    void toggleTransitions(boolean[] sequence, boolean expected) {
        for (boolean flag : sequence) {
            appender.setImmediateFlush(flag);
        }
        assertEquals(expected, appender.isImmediateFlush(), "After applying the toggle sequence, the flag should be " + expected);
    }

//     @ParameterizedTest(name = "{index} => moment={0}, set={1}, expected={2}")
//     @MethodSource("lifecycleProvider")
//     void setImmediateFlushDuringLifecycle(LifecycleMoment moment, boolean setValue, boolean expected) {
//         // For start/stop we need a functional encoder and output stream.
//         Encoder<Object> mockEncoder = mock(Encoder.class);
//         OutputStream mockOut = mock(OutputStream.class);
//         appender.setEncoder(mockEncoder);
//         appender.setOutputStream(mockOut);
//         switch(moment) {
//             case BEFORE_START:
//                 appender.setImmediateFlush(setValue);
//                 // start should not change the flag
//                 assertDoesNotThrow(() -> appender.start(), "Starting the appender after setting immediateFlush should not throw");
//                 break;
//             case AFTER_START:
//                 // start first
//                 assertDoesNotThrow(() -> appender.start(), "Starting the appender should not throw");
//                 appender.setImmediateFlush(setValue);
//                 break;
//             case AFTER_STOP:
//                 // start then stop
//                 assertDoesNotThrow(() -> {
//                     appender.start();
//                     appender.stop();
//                 }, "Start/stop sequence should not throw");
//                 // now set the flag
//                 appender.setImmediateFlush(setValue);
//                 break;
//         }
//         // Verify the final state matches expectation
//         assertEquals(expected, appender.isImmediateFlush(), "After lifecycle moment " + moment + " and setting to " + setValue + ", isImmediateFlush() should be " + expected);
//     }
}