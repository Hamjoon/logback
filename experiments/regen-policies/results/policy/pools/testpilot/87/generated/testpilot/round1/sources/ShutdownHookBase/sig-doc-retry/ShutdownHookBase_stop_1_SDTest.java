package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ShutdownHookBase_stop_1_SDTest {

    @Test
    public void testStop() {
        // ----- Scenario 1: a non‑null Context -----
        // Create a mock Context that also implements LifeCycle so we can verify stop()
        Context mockContext = Mockito.mock(Context.class,
                Mockito.withSettings().extraInterfaces(LifeCycle.class));

        TestHook hookWithContext = new TestHook(mockContext);

        // invoke the protected stop() via the public wrapper
        hookWithContext.callStop();

        // verify that the context's stop() method was called exactly once
        LifeCycle mockLifeCycle = (LifeCycle) mockContext;
        Mockito.verify(mockLifeCycle, Mockito.times(1)).stop();

        // ----- Scenario 2: a null Context -----
        TestHook hookWithNullContext = new TestHook(null);

        // should not throw any exception even though the context is null
        try {
            hookWithNullContext.callStop();
        } catch (Exception e) {
            fail("stop() should not throw when context is null, but threw: " + e);
        }
        // No further verification needed – the method should simply return silently
    }

    /**
     * Minimal concrete subclass exposing the protected {@code stop()} method for testing.
     */
    private static class TestHook extends ShutdownHookBase {
        TestHook(Context context) {
            super();                     // ShutdownHookBase has a no‑arg constructor
            if (context != null) {
                setContext(context);    // inject the mock Context
            }
        }

        /** Calls the protected {@code stop()} method of {@link ShutdownHookBase}. */
        void callStop() {
            super.stop();
        }

        /** Required abstract method from {@link Runnable}. */
        @Override
        public void run() {
            // No‑op for the purpose of this test
        }
    }
}
