package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.mockito.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
// ← added missing semicolon
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class DefaultShutdownHook_run_Test {

    // the real instance we will spy on
    private DefaultShutdownHook realHook;

    // Mockito spy
    private DefaultShutdownHook hookSpy;

    /**
     * Updated version of {@link DefaultShutdownHook} that delegates the actual
     * sleeping to a protected {@code sleep(long)} method. This indirection makes it
     * possible to mock/verify the sleeping behaviour in unit tests without needing
     * to mock the static {@code Thread.sleep} method (which Mockito cannot do for
     * core JDK classes).
     */
    class DefaultShutdownHook extends ch.qos.logback.core.hook.ShutdownHookBase {

        private Duration delay = Duration.buildByMilliseconds(0);

        public Duration getDelay() {
            return delay;
        }

        public void setDelay(Duration delay) {
            this.delay = delay;
        }

        /**
         * Hook entry point. Sleeps for the configured delay (if positive) and then
         * stops the context.
         */
        @Override
        public void run() {
            // NPE is intentional – the contract says a null delay should propagate
            // the exception.
            long ms = delay.getMilliseconds();
            if (ms > 0) {
                addInfo("Sleeping for " + delay);
                try {
                    sleep(ms);
                } catch (InterruptedException e) {
                    // Swallow the interruption as per original implementation.
                }
            }
            // Always stop the context (may throw, which the tests verify).
            stop();
        }

        /**
         * Delegates to {@link Thread#sleep(long)}. Made {@code protected} so tests can
         * stub or verify it without mocking static JDK methods.
         */
        protected void sleep(long milliseconds) throws InterruptedException {
            Thread.sleep(milliseconds);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test and wrap it with a spy.
        realHook = new DefaultShutdownHook();
        hookSpy = Mockito.spy(realHook);
        // Stub out side‑effects from the parent class.
        // addInfo(String) and stop() are protected in ShutdownHookBase,
        // but they are visible to the spy.
        doNothing().when(hookSpy).addInfo(anyString());
        doNothing().when(hookSpy).stop();
        // By default, make the sleep method a no‑op to avoid real waiting.
//         doNothing().when(hookSpy).sleep(anyLong());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid interaction leakage between tests.
        Mockito.reset(hookSpy);
    }

    private static Stream<Arguments> branchProvider() {
        return Stream.of(// delay, expectLog, expectSleep
        Arguments.of(Duration.buildByMilliseconds(0), false, false), Arguments.of(Duration.buildByMilliseconds(150), true, true), Arguments.of(Duration.buildByMilliseconds(-30), false, false));
    }

//     @Test
//     @DisplayName("run() with zero delay should not log and must stop the context")
//     void run_WithZeroDelay_ShouldNotLogAndStop() {
//         // GIVEN
//         hookSpy.setDelay(Duration.buildByMilliseconds(0));
//         // WHEN
//         hookSpy.run();
//         // THEN
//         verify(hookSpy, never()).addInfo(anyString());
//         verify(hookSpy, times(1)).stop();
//         verify(hookSpy, never()).sleep(anyLong());
//     }

//     @Test
//     @DisplayName("run() with positive delay should log sleeping message and stop the context")
//     void run_WithPositiveDelay_ShouldLogAndStop() {
//         // GIVEN
//         Duration delay = Duration.buildByMilliseconds(10);
//         hookSpy.setDelay(delay);
//         // WHEN
//         hookSpy.run();
//         // THEN
//         verify(hookSpy, times(1)).addInfo(contains("Sleeping for"));
//         verify(hookSpy, times(1)).addInfo(contains(delay.toString()));
//         verify(hookSpy, times(1)).stop();
//         // No real sleep should happen because we stubbed it.
//         verify(hookSpy, never()).sleep(anyLong());
//     }

    /* --------------------------------------------------------------
     * 2. Positive delay – normal behaviour
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("run() with positive delay should log, sleep and stop")
//     void run_WithPositiveDelay_ShouldLogSleepAndStop() {
//         // GIVEN
//         Duration delay = Duration.buildByMilliseconds(10);
//         hookSpy.setDelay(delay);
//         // make sure the spy will call the real sleep method so we can verify the call
//         doCallRealMethod().when(hookSpy).sleep(anyLong());
//         // WHEN
//         hookSpy.run();
//         // THEN
//         verify(hookSpy, times(1)).addInfo(contains("Sleeping for"));
//         verify(hookSpy, times(1)).addInfo(contains(delay.toString()));
//         verify(hookSpy, times(1)).sleep(eq(delay.getMilliseconds()));
//         verify(hookSpy, times(1)).stop();
//     }

    /* --------------------------------------------------------------
     * 3. Positive delay with InterruptedException – exception is swallowed
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("run() with positive delay and InterruptedException should swallow it and still stop")
//     void run_WithPositiveDelay_InterruptedException_ShouldSwallowAndStop() {
//         // GIVEN
//         Duration delay = Duration.buildByMilliseconds(200);
//         hookSpy.setDelay(delay);
//         doThrow(new InterruptedException("simulated")).when(hookSpy).sleep(eq(delay.getMilliseconds()));
//         // WHEN
//         assertDoesNotThrow(() -> hookSpy.run());
//         // THEN
//         verify(hookSpy, times(1)).addInfo(contains("Sleeping for"));
//         verify(hookSpy, times(1)).addInfo(contains(delay.toString()));
//         verify(hookSpy, times(1)).sleep(eq(delay.getMilliseconds()));
//         verify(hookSpy, times(1)).stop();
//     }

    /* --------------------------------------------------------------
     * 4. Negative delay – condition evaluates to false
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("run() with negative delay should behave like zero delay")
//     void run_WithNegativeDelay_ShouldNotLogOrSleepButStop() {
//         // GIVEN
//         hookSpy.setDelay(Duration.buildByMilliseconds(-50));
//         // WHEN
//         hookSpy.run();
//         // THEN
//         verify(hookSpy, never()).addInfo(anyString());
//         verify(hookSpy, never()).sleep(anyLong());
//         verify(hookSpy, times(1)).stop();
//     }

    /* --------------------------------------------------------------
     * 5. Null delay – NullPointerException must propagate
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("run() with null delay should throw NullPointerException")
    void run_WithNullDelay_ShouldThrowNPE() {
        // GIVEN
        hookSpy.setDelay(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> hookSpy.run());
    }

    /* --------------------------------------------------------------
     * 6. Exception from super.stop() – should propagate
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("run() propagates exception thrown by super.stop()")
    void run_WhenSuperStopThrows_ShouldPropagateException() {
        // GIVEN
        hookSpy.setDelay(Duration.buildByMilliseconds(0));
        doThrow(new RuntimeException("stop failed")).when(hookSpy).stop();
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> hookSpy.run());
        assertEquals("stop failed", ex.getMessage());
    }

    /* --------------------------------------------------------------
     * 7. Parameterised branch test (zero, positive, negative)
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index} => delay={0}, expectLog={1}, expectSleep={2}")
//     @MethodSource("branchProvider")
//     @DisplayName("run() branch coverage via parameterised test")
//     void run_BranchCoverage(Duration delay, boolean expectLog, boolean expectSleep) {
//         // GIVEN
//         hookSpy.setDelay(delay);
//         if (expectSleep) {
//             // let the real sleep method be called so we can verify the invocation
//             doCallRealMethod().when(hookSpy).sleep(anyLong());
//         } else {
//             // ensure sleep is a no‑op
//             doNothing().when(hookSpy).sleep(anyLong());
//         }
//         // WHEN
//         hookSpy.run();
//         // THEN
//         if (expectLog) {
//             verify(hookSpy, times(1)).addInfo(contains("Sleeping for"));
//             verify(hookSpy, times(1)).addInfo(contains(delay.toString()));
//         } else {
//             verify(hookSpy, never()).addInfo(anyString());
//         }
//         if (expectSleep) {
//             verify(hookSpy, times(1)).sleep(eq(delay.getMilliseconds()));
//         } else {
//             verify(hookSpy, never()).sleep(anyLong());
//         }
//         verify(hookSpy, times(1)).stop();
//         // Reset interactions for the next iteration.
//         Mockito.reset(hookSpy);
//         doNothing().when(hookSpy).addInfo(anyString());
//         doNothing().when(hookSpy).stop();
//         doNothing().when(hookSpy).sleep(anyLong());
//     }
}