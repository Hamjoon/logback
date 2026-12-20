package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Stream;
import java.io.File;

class TriggeringPolicyBase_isStarted_Test {

    /**
     * Instance of a concrete subclass used in the tests.
     */
    private TriggeringPolicyBase<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create an anonymous concrete implementation of the abstract class.
        // The only abstract method to implement is {@code isTriggeringEvent}.
        policy = new TriggeringPolicyBase<>() {

            @Override
            public boolean isTriggeringEvent(File file, Object event) {
                // For the purpose of these lifecycle tests the actual logic is irrelevant.
                // Return false so that no triggering occurs.
                return false;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern consistent.
        policy = null;
    }

    private static Stream<Arguments> provideDirectSetValues() {
        return Stream.of(Arguments.of(true), Arguments.of(false));
    }

    private static Stream<Arguments> provideActionSequences() {
        return Stream.of(// start -> stop => stopped
        Arguments.of(List.of("start", "stop"), false), // stop (no‑op) -> start => started
        Arguments.of(List.of("stop", "start"), true), // start twice (idempotent) => started
        Arguments.of(List.of("start", "start"), true), // stop twice (idempotent) => stopped
        Arguments.of(List.of("stop", "stop"), false));
    }

    @Test
    @DisplayName("isStarted() returns false before the policy is started")
    void shouldReturnFalseWhenNotStarted() {
        // given – policy created in @BeforeEach (implicitly not started)
        // when
        boolean started = policy.isStarted();
        // then
        assertFalse(started, "Policy should report not started before start() is invoked");
    }

    @Test
    @DisplayName("isStarted() returns true after start() is called")
    void shouldReturnTrueAfterStart() {
        // given
        // start() is implemented in TriggeringPolicyBase
        policy.start();
        // when
        boolean started = policy.isStarted();
        // then
        assertTrue(started, "Policy should report started after start() is invoked");
    }

    @Test
    @DisplayName("isStarted() returns false after stop() is called")
    void shouldReturnFalseAfterStop() {
        // given
        // ensure it is started first
        policy.start();
        // then stop it
        policy.stop();
        // when
        boolean started = policy.isStarted();
        // then
        assertFalse(started, "Policy should report not started after stop() is invoked");
    }

    @ParameterizedTest(name = "[{index}] directSet = {0}")
    @MethodSource("provideDirectSetValues")
    @DisplayName("isStarted() reflects the value set via reflection")
    void shouldReflectDirectlySetStartFlag(boolean directSet) throws Exception {
        // given – use reflection to set the private field
        Field startField = TriggeringPolicyBase.class.getDeclaredField("start");
        startField.setAccessible(true);
        startField.set(policy, directSet);
        // when
        boolean result = policy.isStarted();
        // then
        assertEquals(directSet, result, "isStarted() must return the value that was set directly on the private 'start' field");
    }

    @ParameterizedTest(name = "[{index}] actions = {0}")
    @MethodSource("provideActionSequences")
    @DisplayName("isStarted() after a sequence of start/stop actions")
    void shouldFollowStateTransitions(List<String> actions, boolean expected) {
        // given – execute the actions in order
        actions.forEach(action -> {
            switch(action) {
                case "start" ->
                    policy.start();
                case "stop" ->
                    policy.stop();
                default ->
                    fail("Unsupported action: " + action);
            }
        });
        // when
        boolean actual = policy.isStarted();
        // then
        assertEquals(expected, actual, () -> "After actions " + actions + " the policy should be " + (expected ? "started" : "stopped"));
    }
}
