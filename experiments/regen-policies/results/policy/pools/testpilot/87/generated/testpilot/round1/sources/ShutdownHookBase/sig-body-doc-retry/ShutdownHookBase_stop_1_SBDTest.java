package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ShutdownHookBase#stop()}.
 */
public class ShutdownHookBase_stop_1_SBDTest {

    /**
     * Verifies that {@code stop()} invokes {@code ContextBase.stop()} when the
     * hook's context is a {@link ContextBase}, and does nothing (i.e. does not
     * throw) when the context is some other {@link Context} implementation.
     */
    @Test
    public void testStop() {
        // ----- case 1: context is a ContextBase -----
        // create a mock ContextBase
        ContextBase mockContextBase = Mockito.mock(ContextBase.class);

        // create a concrete subclass that exposes the protected stop()
        TestShutdownHook hookWithBase = new TestShutdownHook();
        hookWithBase.setContext(mockContextBase);

        // invoke the protected stop() via the public wrapper
        hookWithBase.invokeStop();

        // verify that ContextBase.stop() was called exactly once
        Mockito.verify(mockContextBase, Mockito.times(1)).stop();

        // ----- case 2: context is NOT a ContextBase -----
        // create a mock of the generic Context interface (not a ContextBase)
        Context mockOtherContext = Mockito.mock(Context.class);

        TestShutdownHook hookWithOther = new TestShutdownHook();
        hookWithOther.setContext(mockOtherContext);

        // this should not throw any exception and must not attempt to cast
        // to ContextBase, therefore no stop() call on the mock (it doesn't have one)
        hookWithOther.invokeStop();

        // No further verification needed – the absence of an exception means the
        // method behaved correctly for a non‑ContextBase context.
    }

    /**
     * Simple concrete subclass that makes {@code stop()} accessible for testing.
     */
    private static class TestShutdownHook extends ShutdownHookBase {
        /** Exposes the protected {@code stop()} method. */
        void invokeStop() {
            super.stop();
        }

        /** Required implementation of {@link Runnable#run()}. */
        @Override
        public void run() {
            // No‑op for testing purposes.
        }
    }
}
