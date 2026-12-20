package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Unit test for {@link ShutdownHookBase#stop()}.
 *
 * <p>The original test failed because {@link ShutdownHookBase} is an abstract class that
 * implements {@link Runnable}.  The anonymous subclass therefore had to provide an
 * implementation of {@code run()} and could not reduce the visibility of the
 * {@code addInfo(String)} method (it is {@code public} in {@link ch.qos.logback.core.spi.ContextAware}).
 *
 * <p>This fixed version supplies a no‑op {@code run()} implementation and overrides
 * {@code addInfo} with the correct {@code public} visibility, allowing the test to compile
 * and verify the expected behaviour of {@code stop()}.
 */
public class ShutdownHookBase_stop_1_SBDTest {

    @Test
    public void testStop() {
        // Create a concrete instance of the abstract ShutdownHookBase that suppresses logging.
        ShutdownHookBase hook = new ShutdownHookBase() {
            @Override
            public void run() {
                // No‑op – the hook is not actually started in this test.
            }

            @Override
            public void addInfo(String msg) {
                // No‑op to avoid NPEs from a missing StatusManager in the mock context.
            }
        };

        // -------------------------------------------------
        // Scenario 1: the hook's context is a ContextBase.
        // -------------------------------------------------
        ContextBase mockContextBase = Mockito.mock(ContextBase.class);
        hook.setContext(mockContextBase);

        // Invoke the method under test.
        hook.stop();

        // Verify that the ContextBase.stop() method was called exactly once.
        Mockito.verify(mockContextBase, Mockito.times(1)).stop();

        // -------------------------------------------------
        // Scenario 2: the hook's context is a generic Context (not a ContextBase).
        // -------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        hook.setContext(mockContext);

        // This should complete without throwing and without attempting to call stop() on the context.
        hook.stop();

        // No further verification is required – the absence of an exception means the
        // method behaved correctly for a non‑ContextBase context.
    }
}
