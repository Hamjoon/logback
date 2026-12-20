package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TrivialStatusListener_isStarted_Test {

    private TrivialStatusListener listener;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        listener = new TrivialStatusListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        listener = null;
    }

    /**
     * Supplies the argument sets for {@link #shouldRespectActionSequences}.
     *
     * <p>Each {@code Arguments} instance contains:
     * <ul>
     *   <li>a {@code List<String>} describing the actions to perform</li>
     *   <li>a {@code Status} mock (or {@code null} when not required)</li>
     *   <li>the expected boolean result of {@code isStarted()}</li>
     * </ul>
     * </p>
     */
    static Stream<Arguments> actionSequencesProvider() {
        // Helper mock status – reused where needed
        Status dummyStatus = mock(Status.class);
        return Stream.of(// 1. start → start  => true
        Arguments.of(List.of("start", "start"), null, true), // 2. stop (never started) => false
        Arguments.of(List.of("stop"), null, false), // 3. start → stop → start => true
        Arguments.of(List.of("start", "stop", "start"), null, true), // 4. start → addStatus (dummy) => true
        Arguments.of(List.of("start", "addStatus"), dummyStatus, true), // 5. start → stop → stop => false
        Arguments.of(List.of("start", "stop", "stop"), null, false));
    }

    @Test
    @DisplayName("isStarted() should return false before the listener is started")
    void shouldReturnFalseWhenNotStarted() {
        // given – a newly created listener (handled in @BeforeEach)
        // when
        boolean started = listener.isStarted();
        // then
        assertFalse(started, "Listener should not be started immediately after construction");
    }

    @Test
    @DisplayName("isStarted() should return true after start() is invoked")
    void shouldReturnTrueAfterStart() {
        // given – a freshly created listener
        // when
        // start the listener
        listener.start();
        boolean started = listener.isStarted();
        // then
        assertTrue(started, "Listener should report started after start() is called");
    }

    @Test
    @DisplayName("isStarted() should return false after stop() is invoked following start()")
    void shouldReturnFalseAfterStop() {
        // given – a listener that has been started
        listener.start();
        // when
        // stop the listener
        listener.stop();
        boolean started = listener.isStarted();
        // then
        assertFalse(started, "Listener should report not started after stop() is called");
    }

    /**
     * Executes a sequence of actions (start, stop, addStatus) on the listener
     * and asserts the final value of {@link TrivialStatusListener#isStarted()}.
     *
     * @param actions   ordered list of actions to perform
     * @param status    a {@link Status} instance to use when the action list
     *                  contains {@code "addStatus"}; may be {@code null} when
     *                  not needed
     * @param expected  the expected result of {@code isStarted()} after all
     *                  actions have been applied
     */
    @ParameterizedTest(name = "[{index}] actions={0} ⇒ expected={2}")
    @MethodSource("actionSequencesProvider")
    @DisplayName("isStarted() with various action sequences")
    void shouldRespectActionSequences(List<String> actions, Status status, boolean expected) {
        // Apply each action in order
        for (String action : actions) {
            switch(action) {
                case "start":
                    listener.start();
                    break;
                case "stop":
                    listener.stop();
                    break;
                case "addStatus":
                    // Guard against a null status – the test data always supplies one
                    assertNotNull(status, "Status must be provided for addStatus action");
                    listener.addStatusEvent(status);
                    break;
                default:
                    fail("Unsupported action: " + action);
            }
        }
        // Verify the final started flag
        assertEquals(expected, listener.isStarted(), () -> String.format("After actions %s, expected isStarted()=%s", actions, expected));
    }
}