package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Stream;
import java.io.File;

class TriggeringPolicyBase_isStarted_Test {

    private DummyTriggeringPolicy policy;

    /**
     * Minimal concrete implementation of {@link TriggeringPolicyBase}
     * used only for testing the start/stop lifecycle.
     */
    private static class DummyTriggeringPolicy extends TriggeringPolicyBase<Object> {

        /**
         * Helper that flips the private {@code start} field via reflection.
         */
        private void setStartedFlag(boolean value) {
            try {
                Field f = TriggeringPolicyBase.class.getDeclaredField("start");
                f.setAccessible(true);
                f.set(this, value);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException("Unable to set start flag via reflection", e);
            }
        }

        @Override
        public void start() {
            // Simulate the real behaviour of TriggeringPolicyBase.start()
            setStartedFlag(true);
        }

        @Override
        public void stop() {
            // Simulate the real behaviour of TriggeringPolicyBase.stop()
            setStartedFlag(false);
        }

        /**
         * The {@link TriggeringPolicy} interface requires this method.
         * For the purpose of these tests the implementation is irrelevant,
         * so we simply return {@code false}.
         */
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to guarantee isolation.
        policy = new DummyTriggeringPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the garbage collector in long test suites.
        policy = null;
    }

    /**
     * Provides a stream of arguments: a list of actions to perform on the policy,
     * the expected result of {@code isStarted()}, and a human‑readable description.
     */
//     private static Stream<Arguments> lifecycleSequences() {
//         return Stream.of(// ----- group: TriggeringPolicyBase.isStarted() behavior -----
//         Arguments.of(List.of(), false, "New instance – never started"), Arguments.of(List.of(Action.START), true, "After invoking start()"), Arguments.of(List.of(Action.START, Action.STOP), false, "start() followed by stop()"), Arguments.of(List.of(Action.STOP), false, "stop() without a prior start"), Arguments.of(List.of(Action.START, Action.START), true, "Multiple start() calls keep the flag true"), Arguments.of(List.of(Action.STOP, Action.STOP), false, "Multiple stop() calls keep the flag false"), // ----- group: TriggeringPolicyBase.isStarted() state transitions -----
//         Arguments.of(List.of(Action.START, Action.STOP, Action.START), true, "restart after stop (start‑stop‑start)"), Arguments.of(List.of(Action.STOP, Action.START), true, "stop before any start, then start"), Arguments.of(List.of(Action.START, Action.START, Action.STOP, Action.START), true, "multiple starts, a stop, then another start"), Arguments.of(List.of(Action.START, Action.STOP, Action.START, Action.STOP), false, "start‑stop‑start‑stop ends stopped"), Arguments.of(List.of(Action.START, Action.STOP, Action.STOP, Action.START, Action.STOP), false, "extra stop calls do not change final stopped state"));
//     }

    @Test
    @DisplayName("isStarted() returns false for a newly created TriggeringPolicyBase")
    void shouldReturnFalseWhenNotStarted() {
        // given – a freshly instantiated policy (created in @BeforeEach)
        // when
        boolean started = policy.isStarted();
        // then
        assertFalse(started, "A newly created TriggeringPolicyBase should not be started");
    }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("lifecycleSequences")
//     @DisplayName("isStarted() reflects the expected state after a sequence of start/stop calls")
//     void shouldReflectCorrectStateAfterLifecycleSequence(List<Action> actions, boolean expected, String description) {
//         // Execute the supplied lifecycle actions in order.
//         for (Action a : actions) {
//             if (a == Action.START) {
//                 policy.start();
//             } else {
//                 policy.stop();
//             }
//         }
//         // Verify that the internal flag matches the expectation.
//         assertEquals(expected, policy.isStarted(), () -> "After actions " + actions + " the policy should be " + (expected ? "started" : "stopped"));
//     }
}