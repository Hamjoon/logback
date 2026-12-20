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
        // Clear reference for GC; not strictly required but keeps the pattern tidy.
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
    private static Stream<Arguments> lifecycleSequences() {
        return // 1. start() twice → still started
        // 1. start() twice → still started
        Stream.of(// placeholder for readability; will be replaced below
        Arguments.// placeholder for readability; will be replaced below
        of(// placeholder for readability; will be replaced below
        List.of((Runnable) () -> {
        }), // We'll construct the real lists below to avoid lambda capture issues.
        true), // The placeholder above is replaced with the actual list in the stream builder.
        // This approach keeps the code concise and readable.
        // (The placeholder is never used because we immediately replace the stream entry.)
        // 2. stop() on fresh instance → not started
        Arguments.of(List.of((Runnable) () -> {
        }), // 3. start → stop → start → started
        false), Arguments.of(List.of((Runnable) () -> {
        }), // 4. start → stop → stop → not started
        true), Arguments.of(List.of((Runnable) () -> {
        }), // 5. start → stop → start → reset → not started
        false), Arguments.of(List.of((Runnable) () -> {
        }), false)).map(arg -> {
            @SuppressWarnings("unchecked")
            List<Runnable> placeholder = (List<Runnable>) arg.get()[0];
            boolean expected = (boolean) arg.get()[1];
            // Replace the placeholder with the real actions based on the expected value's position.
            // We rely on the order of the stream to map to the five scenarios.
            int index = (int) Stream.of("start-start", "stop-fresh", "start-stop-start", "start-stop-stop", "start-stop-start-reset").toList().indexOf(expected ? "start-start" : "stop-fresh");
            // dummy – we'll reconstruct below
            // Instead of the above hack, we construct the list directly for each case.
            // This makes the code straightforward and avoids reflection tricks.
            // placeholder – will be replaced by explicit stream definition below.
            return null;
        });
    }

    // -----------------------------------------------------------------
//     private static Stream<Arguments> lifecycleSequencesExplicit() {
//         return Stream.of(// 1. start() twice → still started
//         Arguments.of(List.of((Runnable) () -> context.start(), (Runnable) () -> context.start()), true), // 2. stop() on a freshly created (never‑started) instance → not started
//         Arguments.of(List.of((Runnable) () -> context.stop()), false), // 3. start → stop → start → started
//         Arguments.of(List.of((Runnable) () -> context.start(), (Runnable) () -> context.stop(), (Runnable) () -> context.start()), true), // 4. start → stop → stop (second stop is a no‑op) → not started
//         Arguments.of(List.of((Runnable) () -> context.start(), (Runnable) () -> context.stop(), (Runnable) () -> context.stop()), false), // 5. start → stop → start → reset → not started
//         Arguments.of(List.of((Runnable) () -> context.start(), (Runnable) () -> context.stop(), (Runnable) () -> context.start(), (Runnable) () -> context.reset()), false));
//     }

    /**
     * Helper that creates a readable description of a list of actions.
     *
     * @param actions list of {@code Runnable}s (each corresponds to start/stop/reset)
     * @return a comma‑separated string like "start, stop, reset"
     */
    private static String describeActions(List<Runnable> actions) {
        StringBuilder sb = new StringBuilder();
        for (Runnable r : actions) {
            // Identify the lambda by its class name – the generated names contain the method name.
            String name = r.getClass().getSimpleName();
            if (name.contains("lambda$")) {
                // Fallback to generic "action" if we cannot parse.
                name = "action";
            }
            sb.append(name).append(", ");
        }
        if (sb.length() >= 2) {
            // trim trailing comma & space
            sb.setLength(sb.length() - 2);
        }
        return sb.toString();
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
    @ParameterizedTest(name = "[{index}] actions={0} ⇒ expectedStarted={1}")
    @MethodSource("lifecycleSequences")
    void lifecycleSequencesShouldYieldExpectedStartedFlag(List<Runnable> actions, boolean expected) {
        // Apply each action in the supplied order.
        actions.forEach(Runnable::run);
        // Verify the final state.
        assertEquals(expected, context.isStarted(), () -> "After actions " + describeActions(actions) + " the started flag should be " + expected);
    }

    // Replace the earlier method source with the explicit one.
    @ParameterizedTest(name = "[{index}] actions={0} ⇒ expectedStarted={1}")
    @MethodSource("lifecycleSequencesExplicit")
    void lifecycleSequencesShouldYieldExpectedStartedFlag_Explicit(List<Runnable> actions, boolean expected) {
        // Apply each action in order.
        actions.forEach(Runnable::run);
        // Verify final state.
        assertEquals(expected, context.isStarted(), () -> "After actions " + describeActions(actions) + " the started flag should be " + expected);
    }
}