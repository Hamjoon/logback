package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class UnsynchronizedAppenderBase_isStarted_Test {

    private TestAppender appender;

    /**
     * Simple concrete appender used for testing.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op: we are only interested in the lifecycle behaviour.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid state leakage.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to clean up any internal state.
        if (appender.isStarted()) {
            appender.stop();
        }
        appender = null;
    }

    /**
     * Supplies all scenario definitions extracted from the JSON test cases.
     *
     * @return a stream of arguments for the parameterised test
     */
    private static Stream<Arguments> provideIsStartedScenarios() {
        return Stream.of(// start() twice → true
        Arguments.of("Calling start() twice should keep the appender in the started state (true).", List.of("start", "start"), true), // stop() without start → false
        Arguments.of("Calling stop() on an appender that has never been started should leave the flag false.", List.of("stop"), false), // start → stop → start → true
        Arguments.of("Sequence start() → stop() → start() should result in started = true.", List.of("start", "stop", "start"), true), // start → stop → stop → false
        Arguments.of("After calling start() once and then stop() twice, the appender should remain stopped (false).", List.of("start", "stop", "stop"), false), // start, start, stop → false
        Arguments.of("Calling start() twice followed by a single stop() should leave the appender stopped (false).", List.of("start", "start", "stop"), false), // start three times → true
        Arguments.of("Calling start() three times in a row should keep the appender in the started state (true).", List.of("start", "start", "start"), true), // stop (never started) then start → true
        Arguments.of("Calling stop() on a never‑started appender (no effect) and then start() should set the flag to true.", List.of("stop", "start"), true), // alternating start/stop/start/stop → false
        Arguments.of("Alternating start/stop/start/stop results in the appender being stopped (false).", List.of("start", "stop", "start", "stop"), false), // start → stop → start → stop → start → true
        Arguments.of("Sequence start → stop → start → stop → start should end with the appender started (true).", List.of("start", "stop", "start", "stop", "start"), true), // no actions, repeated isStarted() calls → false
        Arguments.of("Invoking isStarted() repeatedly without any start/stop calls should consistently return false.", List.of(), false), // start, stop, start, stop, stop → false
        Arguments.of("Calling start(), then stop(), then start(), then stop(), then stop() again should leave the appender stopped (false).", List.of("start", "stop", "start", "stop", "stop"), false));
    }

    @Test
    void isStarted_ShouldReturnFalse_ByDefault() {
        // given – a newly created appender (setup in @BeforeEach)
        // when
        boolean started = appender.isStarted();
        // then
        assertFalse(started, "Appender should not be started immediately after construction");
    }

    @Test
    void isStarted_ShouldReturnTrue_AfterStart() {
        // given
        appender.start();
        // when
        boolean started = appender.isStarted();
        // then
        assertTrue(started, "Appender should report started after invoking start()");
    }

    @Test
    void isStarted_ShouldReturnFalse_AfterStop() {
        // given
        appender.start();
        assertTrue(appender.isStarted(), "Precondition failed: appender should be started");
        // when
        appender.stop();
        boolean started = appender.isStarted();
        // then
        assertFalse(started, "Appender should report not started after invoking stop()");
    }

    /**
     * Executes a sequence of {@code start()} / {@code stop()} calls on the appender
     * and asserts the final value of {@link UnsynchronizedAppenderBase#isStarted()}.
     *
     * @param description human‑readable description of the scenario (used as test name)
     * @param actions     ordered list of actions; each element must be either "start" or "stop"
     * @param expected    the expected result of {@code isStarted()} after all actions
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideIsStartedScenarios")
    void isStarted_VariousSequences(String description, List<String> actions, boolean expected) {
        // Apply the actions in order.
        for (String action : actions) {
            switch(action) {
                case "start" ->
                    appender.start();
                case "stop" ->
                    appender.stop();
                default ->
                    throw new IllegalArgumentException("Unsupported action: " + action);
            }
        }
        // Verify the final state.
        assertEquals(expected, appender.isStarted(), () -> "After actions %s, expected isStarted() to be %s".formatted(actions, expected));
    }
}