package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TrivialStatusListener_stop_Test {

    private TrivialStatusListener listener;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        listener = new TrivialStatusListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (not strictly required)
        listener = null;
    }

    /**
     * Supplies the three scenarios required by the JSON test cases.
     *
     * @return a stream of arguments: description + lambda performing the actions
     */
    private static Stream<Arguments> stopScenarios() {
        return Stream.of(// 1) stop() without a prior start()
        Arguments.of("Calling stop() when the listener has not been started", (Consumer<TrivialStatusListener>) l -> l.stop()), // 2) start() then stop()
        Arguments.of("Calling start() then stop() should reset the flag", (Consumer<TrivialStatusListener>) l -> {
            l.start();
            l.stop();
        }), // 3) multiple stop() calls (idempotent)
        Arguments.of("Calling stop() multiple times should keep the flag false", (Consumer<TrivialStatusListener>) l -> {
            l.stop();
            l.stop();
            l.stop();
        }));
    }

    @Test
    @DisplayName("stop() should set the listener to not started when it was started")
    void stopShouldResetStartedFlag() {
        // given: the listener has been started
        // assumes start() sets the internal flag to true
        listener.start();
        // pre‑condition check
        assertTrue(listener.isStarted(), "Listener should be started before invoking stop()");
        // when: stop is invoked
        listener.stop();
        // then: the listener reports it is no longer started
        assertFalse(listener.isStarted(), "Listener should not be started after stop()");
    }

    @Test
    @DisplayName("stop() should be safe to call when the listener is not started")
    void stopWhenNotStartedShouldNotThrow() {
        // given: the listener has never been started (default state)
        // when / then: calling stop() must not throw and the state stays false
        assertDoesNotThrow(() -> listener.stop(), "stop() should not throw when listener is not started");
        assertFalse(listener.isStarted(), "Listener should remain not started after stop()");
    }

    /**
     * Parameterized test that executes each scenario described in the JSON
     * test cases and verifies that after the actions the listener is not started.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("stopScenarios")
    @DisplayName("stop() scenarios derived from JSON test cases")
    void stopScenariosShouldResultInNotStarted(String description, Consumer<TrivialStatusListener> actions) {
        // Ensure the listener starts in a known state (not started)
        assertFalse(listener.isStarted(), "Pre‑condition: listener must be not started before the scenario");
        // Execute the scenario‑specific actions (e.g., start, stop, multiple stops)
        actions.accept(listener);
        // After any combination, the listener must report not started
        assertFalse(listener.isStarted(), description + ": listener should be not started after actions");
    }
}
