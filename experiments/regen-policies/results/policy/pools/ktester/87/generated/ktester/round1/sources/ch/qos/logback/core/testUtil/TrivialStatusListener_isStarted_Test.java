package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrivialStatusListener_isStarted_Test {

    /**
     * Instance of the class under test, created before each test method.
     */
    private TrivialStatusListener listener;

    /**
     * Mocked {@link Status} used for {@code addStatusEvent} tests.
     */
    @Mock
    private Status mockStatus;

    /**
     * Runs before each test – creates a fresh listener instance.
     */
    @BeforeEach
    void setupBeforeEach() {
        listener = new TrivialStatusListener();
    }

    /**
     * Runs after each test – clears the reference to help GC (optional).
     */
    @AfterEach
    void teardownAfterEach() {
        listener = null;
    }

    /**
     * Sets the internal {@code start} flag via reflection.
     *
     * @param l      the listener whose flag should be changed
     * @param value  the desired flag value
     */
    private void setStartFlag(TrivialStatusListener l, boolean value) {
        try {
            Field f = TrivialStatusListener.class.getDeclaredField("start");
            f.setAccessible(true);
            f.setBoolean(l, value);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to set start flag via reflection", e);
        }
    }

    /**
     * Supplies the lifecycle sequences required by the parameterized test above.
     */
    private static Stream<Arguments> cycleProvider() {
        return Stream.of(// start(), stop(), start(), stop(), start()  => true
        Arguments.of(new String[] { "start", "stop", "start", "stop", "start" }, true), // start(), stop(), start(), stop()               => false
        Arguments.of(new String[] { "start", "stop", "start", "stop" }, false));
    }

    /**
     * The listener should not be started immediately after construction.
     */
    @Test
    void whenCreated_thenIsStartedReturnsFalse() {
        // given – listener created in @BeforeEach
        // when
        boolean started = listener.isStarted();
        // then
        assertFalse(started, "A newly created TrivialStatusListener must not be started");
    }

    /**
     * After invoking {@code start()}, {@code isStarted()} should return {@code true}.
     */
    @Test
    void whenStartCalled_thenIsStartedReturnsTrue() {
        // given
        // listener is freshly created and not started
        // when
        listener.start();
        boolean started = listener.isStarted();
        // then
        assertTrue(started, "After calling start(), the listener must report started");
    }

    /**
     * After a start followed by a stop, {@code isStarted()} should return {@code false}.
     */
    @Test
    void whenStartThenStopCalled_thenIsStartedReturnsFalse() {
        // given
        // ensure it is started
        listener.start();
        // when
        listener.stop();
        boolean started = listener.isStarted();
        // then
        assertFalse(started, "After calling stop(), the listener must report not started");
    }

    /**
     * After manually setting the internal flag to true, {@code isStarted()} must reflect it.
     */
    @Test
    void whenStartFlagSetViaReflection_thenIsStartedReturnsTrue() {
        // given
        setStartFlag(listener, true);
        // when
        boolean started = listener.isStarted();
        // then
        assertTrue(started, "When the internal 'start' flag is true, isStarted() must return true");
    }

    /**
     * After manually setting the flag to true and then back to false, {@code isStarted()} returns false.
     */
    @Test
    void whenStartFlagToggledViaReflection_thenIsStartedReturnsFalse() {
        // given
        setStartFlag(listener, true);
        setStartFlag(listener, false);
        // when
        boolean started = listener.isStarted();
        // then
        assertFalse(started, "After resetting the internal 'start' flag to false, isStarted() must return false");
    }

    /**
     * Calling {@code stop()} on a fresh listener must leave the flag false.
     */
    @Test
    void whenStopCalledWithoutPriorStart_thenIsStartedReturnsFalse() {
        // when
        listener.stop();
        boolean started = listener.isStarted();
        // then
        assertFalse(started, "Calling stop() on a non‑started listener must keep it not started");
    }

    /**
     * Calling {@code stop()} first and then {@code start()} results in a started listener.
     */
    @Test
    void whenStopThenStartCalled_thenIsStartedReturnsTrue() {
        // when
        // no effect
        listener.stop();
        listener.start();
        boolean started = listener.isStarted();
        // then
        assertTrue(started, "Calling stop() then start() must leave the listener started");
    }

    /**
     * Invoking {@code start()} twice keeps the listener started.
     */
    @Test
    void whenStartCalledMultipleTimes_thenIsStartedRemainsTrue() {
        // when
        listener.start();
        // second call
        listener.start();
        boolean started = listener.isStarted();
        // then
        assertTrue(started, "Multiple start() calls must keep the listener in the started state");
    }

    /**
     * Calling {@code start()} once and then {@code stop()} twice leaves the listener stopped.
     */
    @Test
    void whenStartThenStopCalledMultipleTimes_thenIsStartedReturnsFalse() {
        // given
        listener.start();
        // when
        listener.stop();
        // extra stop
        listener.stop();
        boolean started = listener.isStarted();
        // then
        assertFalse(started, "After start() followed by two stop() calls the listener must be stopped");
    }

    /**
     * Adding a status event while started must not change the start flag.
     */
    @Test
    void whenStartedAndAddStatusEvent_thenIsStartedRemainsTrue() {
        // given
        listener.start();
        assertTrue(listener.isStarted(), "Precondition: listener must be started");
        // when
        listener.addStatusEvent(mockStatus);
        // then
        assertTrue(listener.isStarted(), "addStatusEvent must not affect the started flag");
        // we do not care about its internals
        verifyNoInteractions(mockStatus);
    }

    /**
     * Adding a status event while not started must not start the listener.
     */
    @Test
    void whenNotStartedAndAddStatusEvent_thenIsStartedRemainsFalse() {
        // precondition: listener is not started
        assertFalse(listener.isStarted(), "Precondition: listener must be not started");
        // when
        listener.addStatusEvent(mockStatus);
        // then
        assertFalse(listener.isStarted(), "addStatusEvent must not change the not‑started flag");
        verifyNoInteractions(mockStatus);
    }

    /**
     * Executes a sequence of lifecycle method calls and verifies the final state.
     *
     * @param actions   a var‑args array describing the sequence (\"start\" or \"stop\")
     * @param expected  the expected result of {@code isStarted()} after the sequence
     */
    @ParameterizedTest(name = "{index} => actions={0}, expected={1}")
    @MethodSource("cycleProvider")
    void whenExecutingLifecycleSequence_thenIsStartedMatchesExpectation(String[] actions, boolean expected) {
        // execute the supplied sequence
        for (String action : actions) {
            if ("start".equalsIgnoreCase(action)) {
                listener.start();
            } else if ("stop".equalsIgnoreCase(action)) {
                listener.stop();
            } else {
                fail("Unsupported action: " + action);
            }
        }
        // verify final state
        assertEquals(expected, listener.isStarted(), () -> "After sequence " + String.join(",", actions) + " the expected started flag is " + expected);
    }
}
