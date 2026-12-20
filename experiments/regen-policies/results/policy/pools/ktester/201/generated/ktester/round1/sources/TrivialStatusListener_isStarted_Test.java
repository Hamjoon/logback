package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrivialStatusListener_isStarted_Test {

    private TrivialStatusListener listener;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid state leakage
        listener = new TrivialStatusListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no stray references remain
        listener = null;
    }

    @Test
    @DisplayName("isStarted() should return false before the listener is started")
    void shouldReturnFalseWhenNotStarted() {
        // given – a newly created listener (handled in @BeforeEach)
        // when
        boolean started = listener.isStarted();
        // then
        assertFalse(started, "Listener should not be started initially");
    }

    @Test
    @DisplayName("isStarted() should return true after start() is invoked")
    void shouldReturnTrueAfterStart() {
        // given – a listener that has not been started yet (handled in @BeforeEach)
        // when
        listener.start();
        boolean started = listener.isStarted();
        // then
        assertTrue(started, "Listener should be started after invoking start()");
    }

    @Test
    @DisplayName("isStarted() should return false after stop() is invoked following start()")
    void shouldReturnFalseAfterStop() {
        // given – a listener that has been started
        listener.start();
        assertTrue(listener.isStarted(), "Pre‑condition failed: listener should be started");
        // when
        listener.stop();
        boolean started = listener.isStarted();
        // then
        assertFalse(started, "Listener should not be started after invoking stop()");
    }

    @Test
    @DisplayName("addStatusEvent should not throw when listener is not started")
    void addStatusEventWhenNotStartedShouldNotThrow() {
        // given
        Status dummyStatus = mock(Status.class);
        // when / then – the method should simply return without exception
        assertDoesNotThrow(() -> listener.addStatusEvent(dummyStatus));
    }

    @Test
    @DisplayName("addStatusEvent should not throw when listener is started")
    void addStatusEventWhenStartedShouldNotThrow() {
        // given
        listener.start();
        Status dummyStatus = mock(Status.class);
        // when / then – the method should simply return without exception
        assertDoesNotThrow(() -> listener.addStatusEvent(dummyStatus));
    }

    /**
     * Parameterized test that drives the lifecycle through a sequence of start/stop
     * operations and checks the resulting {@code isStarted()} value.
     *
     * The CSV columns are:
     * <ul>
     *   <li>firstAction – either "none", "start" or "stop"</li>
     *   <li>secondAction – same possible values, applied after the first</li>
     *   <li>expected – the expected result of {@code isStarted()} after the sequence</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] first={0}, second={1} => expected={2}")
    @CsvSource({ // no lifecycle calls → false
    "'none',   'none',   false", // single start → true
    "'start',  'none',   true", // start then stop → false
    "'start',  'stop',   false", // stop without start (should stay false)
    "'stop',   'none',   false", // stop then start → true
    "'stop',   'start',  true" })
    @DisplayName("isStarted() reflects correct state after arbitrary start/stop sequences")
    void shouldReflectStateAfterSequence(String firstAction, String secondAction, boolean expected) {
        // Apply first action if any
        if ("start".equals(firstAction)) {
            listener.start();
        } else if ("stop".equals(firstAction)) {
            listener.stop();
        }
        // Apply second action if any
        if ("start".equals(secondAction)) {
            listener.start();
        } else if ("stop".equals(secondAction)) {
            listener.stop();
        }
        // Verify the final state
        assertEquals(expected, listener.isStarted(), () -> String.format("After actions %s -> %s, expected isStarted()=%s", firstAction, secondAction, expected));
    }
}
