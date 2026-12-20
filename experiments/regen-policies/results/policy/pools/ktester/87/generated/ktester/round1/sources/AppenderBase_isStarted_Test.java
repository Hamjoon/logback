package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;

class AppenderBase_isStarted_Test {

    private TestAppender appender;

    /**
     * A very small concrete implementation of {@link AppenderBase}.
     */
    private static class TestAppender extends AppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we only care about the lifecycle flags.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender.isStarted()) {
            appender.stop();
        }
        appender = null;
    }

    /**
     * Supplies the idempotent scenarios:
     * <ul>
     *   <li>Start → Start  → should stay started (true)</li>
     *   <li>Stop  → Stop   → should stay stopped (false)</li>
     * </ul>
     */
    private static Stream<Arguments> idempotentStartStopProvider() {
        return Stream.of(Arguments.of(List.of("start", "start"), true), Arguments.of(List.of("stop", "stop"), false));
    }

    /**
     * Provides the two sequential scenarios mentioned above.
     */
    private static Stream<Arguments> sequentialCyclesProvider() {
        return Stream.of(// Start → Stop → Start → Stop → Start => true
        Arguments.of(List.of("start", "stop", "start", "stop", "start"), true), // Start → Start → Stop → Stop => false
        Arguments.of(List.of("start", "start", "stop", "stop"), false));
    }

    @Test
    @DisplayName("isStarted() returns false for a newly created appender")
    void newlyCreatedAppenderIsNotStarted() {
        // given – a fresh appender (created in @BeforeEach)
        // when – we query its started state
        boolean started = appender.isStarted();
        // then – it should be false
        assertFalse(started, "Appender should not be started immediately after construction");
    }

    @Test
    @DisplayName("isStarted() returns true after start() is called")
    void appenderIsStartedAfterStart() {
        // given – a fresh appender
        // when – we start it
        appender.start();
        // then – isStarted() must report true
        assertTrue(appender.isStarted(), "Appender should be started after invoking start()");
    }

    @Test
    @DisplayName("isStarted() returns false after stop() is called following start()")
    void appenderIsNotStartedAfterStop() {
        // given – a started appender
        appender.start();
        assertTrue(appender.isStarted(), "Pre‑condition failed: appender should be started");
        // when – we stop it
        appender.stop();
        // then – it should no longer be started
        assertFalse(appender.isStarted(), "Appender should not be started after invoking stop()");
    }

    @Test
    @DisplayName("Repeated start/stop cycles correctly toggle the started flag")
    void repeatedStartStopCycles() {
        // given – a fresh appender
        for (int i = 0; i < 3; i++) {
            // when – start
            appender.start();
            // then – it is started
            assertTrue(appender.isStarted(), "Cycle " + i + ": appender should be started after start()");
            // when – stop
            appender.stop();
            // then – it is not started
            assertFalse(appender.isStarted(), "Cycle " + i + ": appender should be stopped after stop()");
        }
    }

    /**
     * Idempotent start and stop calls.
     *
     * <p>
     * The {@code actions} list contains a sequence of {@code "start"} and
     * {@code "stop"} strings. After performing the sequence we assert that
     * {@link AppenderBase#isStarted()} matches the expected final state.
     * </p>
     */
    @ParameterizedTest(name = "[{index}] actions={0} → expectedStarted={1}")
    @MethodSource("idempotentStartStopProvider")
    @DisplayName("Idempotent start/stop operations")
    void idempotentStartStopCycles(List<String> actions, boolean expectedStarted) {
        // Execute the supplied actions on the appender.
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
        // Verify the final started flag.
        assertEquals(expectedStarted, appender.isStarted(), () -> "After actions " + actions + " expected isStarted() to be " + expectedStarted);
    }

    /**
     * Sequential start/stop cycles that end in a specific state.
     *
     * <p>
     * This test covers two more complex scenarios described in the JSON:
     * <ol>
     *   <li>Start → Stop → Start → Stop → Start  → final state should be started.</li>
     *   <li>Start → Start → Stop → Stop          → final state should be stopped.</li>
     * </ol>
     * </p>
     */
    @ParameterizedTest(name = "[{index}] actions={0} → expectedStarted={1}")
    @MethodSource("sequentialCyclesProvider")
    @DisplayName("Sequential start/stop cycles")
    void sequentialStartStopCycles(List<String> actions, boolean expectedStarted) {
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
        assertEquals(expectedStarted, appender.isStarted(), () -> "After actions " + actions + " expected isStarted() to be " + expectedStarted);
    }
}
