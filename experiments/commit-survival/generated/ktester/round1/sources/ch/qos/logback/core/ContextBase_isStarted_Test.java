package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
// Allows non‑static @MethodSource methods
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ContextBase_isStarted_Test {

    /**
     * Mocked LifeCycleManager supplied to the test instance.
     */
    @Mock
    LifeCycleManager mockLifeCycleManager;

    /**
     * The ContextBase instance under test.
     */
    TestContextBase context;

    /**
     * Simple concrete subclass that returns the injected LifeCycleManager.
     */
    private static class TestContextBase extends ContextBase {

        private final LifeCycleManager lifeCycleManager;

        TestContextBase(LifeCycleManager lifeCycleManager) {
            this.lifeCycleManager = lifeCycleManager;
        }

        @Override
        protected LifeCycleManager getLifeCycleManager() {
            return lifeCycleManager;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito creates the mockLifeCycleManager automatically because of @Mock.
        context = new TestContextBase(mockLifeCycleManager);
    }

    @AfterEach
    void teardownAfterEach() {
        context = null;
    }

    /**
     * Provides the test data for {@link #lifecycleSequencesShouldYieldExpectedStartedFlag}.
     *
     * Each {@code Arguments} consists of:
     * <ul>
     *   <li>a {@code List<Runnable>} representing the lifecycle calls to perform, and</li>
     *   <li>the expected boolean result of {@code isStarted()}.</li>
     * </ul>
     */
//     private static Stream<Arguments> lifecycleSequences() {
//         return Stream.of(// 1. start() twice → still started
//         Arguments.of(List.of(Action.START, Action.START), true), // 2. stop() on a freshly created (never‑started) instance → not started
//         Arguments.of(List.of(Action.STOP), false), // 3. start → stop → start → started
//         Arguments.of(List.of(Action.START, Action.STOP, Action.START), true), // 4. start → stop → stop (second stop is a no‑op) → not started
//         Arguments.of(List.of(Action.START, Action.STOP, Action.STOP), false), // 5. start → stop → reset → not started
//         Arguments.of(List.of(Action.START, Action.STOP, Action.RESET), false));
//     }

    /**
     * Helper that creates a readable description of a list of actions.
     *
     * @param actions list of {@code Runnable}s (each corresponds to start/stop/reset)
     * @return a comma‑separated string like "start, stop, reset"
     */
//     private static String describeActions(List<Runnable> actions) {
//         return String.join(", ", actions.stream().map(Enum::name).toList());
//     }

    // to the same data provider.
    private static Stream<Arguments> lifecycleSequencesExplicit() {
        return lifecycleSequences();
    }

    @Test
    void startedFlagIsFalseBeforeStart() {
        assertFalse(context.isStarted(), "Context should not be started before start() is invoked.");
    }

    @Test
    void startedFlagBecomesTrueAfterStart() {
        context.start();
        assertTrue(context.isStarted(), "Context should report started after start() is invoked.");
    }

    @Test
    void startedFlagReturnsToFalseAfterStop() {
        context.start();
        assertTrue(context.isStarted(), "Pre‑condition: should be started after start().");
        context.stop();
        assertFalse(context.isStarted(), "Context should not be started after stop() is invoked.");
    }

    /**
     * Executes a sequence of lifecycle actions on the {@link ContextBase}
     * instance and asserts the expected value of {@link ContextBase#isStarted()}.
     *
     * @param actions   ordered list of actions to invoke (start/stop/reset)
     * @param expected  the expected boolean result after all actions
     */
//     @ParameterizedTest(name = "[{index}] actions={0} ⇒ expectedStarted={1}")
//     @MethodSource("lifecycleSequences")
//     void lifecycleSequencesShouldYieldExpectedStartedFlag(List<Runnable> actions, boolean expected) {
//         // Apply each action in the supplied order.
//         for (Action a : actions) {
//             switch(a) {
//                 case START ->
//                     context.start();
//                 case STOP ->
//                     context.stop();
//                 case RESET ->
//                     context.reset();
//             }
//         }
//         // Verify the final state.
//         assertEquals(expected, context.isStarted(), () -> "After actions " + describeActions(actions) + " the started flag should be " + expected);
//     }

    // Replace the earlier method source with the explicit one.
//     @ParameterizedTest(name = "[{index}] actions={0} ⇒ expectedStarted={1}")
//     @MethodSource("lifecycleSequencesExplicit")
//     void lifecycleSequencesShouldYieldExpectedStartedFlag_Explicit(List<Runnable> actions, boolean expected) {
//         // Apply each action in order.
//         for (Action a : actions) {
//             switch(a) {
//                 case START ->
//                     context.start();
//                 case STOP ->
//                     context.stop();
//                 case RESET ->
//                     context.reset();
//             }
//         }
//         // Verify final state.
//         assertEquals(expected, context.isStarted(), () -> "After actions " + describeActions(actions) + " the started flag should be " + expected);
//     }
}