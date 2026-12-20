package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
class ShutdownHookBase_stop_Test {

    @Mock
    ContextBase // will be recognised as a ContextBase
    mockContextBase;

    @Mock
    Context // a generic Context, NOT a ContextBase
    mockContext;

    /**
     * Concrete subclass used only for testing the protected {@code stop()}
     * method.
     */
    private static class TestShutdownHookBase extends ShutdownHookBase {

        /**
         * Delegates to the protected {@code stop()} implementation.
         */
        void invokeStop() {
            super.stop();
        }

        /**
         * {@link ShutdownHookBase} implements {@link Runnable}, whose {@code run()}
         * method is abstract. For the purpose of these tests we provide a no‑op
         * implementation.
         */
        @Override
        public void run() {
            // no‑op – the tests invoke {@code stop()} directly via {@code invokeStop()}
        }

        /**
         * Override {@code addInfo} so that logging does not touch the attached
         * {@link Context}. The original implementation adds a {@code Status}
         * object to the context's {@code StatusManager}, which would be recorded
         * as an interaction on the mock. The tests only need to verify that
         * {@code addInfo} is called, not that it performs any real logging.
         */
        @Override
        public void addInfo(String msg) {
            // Intentionally empty – we just want the method call to be recorded
            // by the Mockito spy used in the tests.
        }
    }

    /**
     * Subclass that overrides {@code getContext()} to throw an exception.
     */
    private static class FaultyGetContextShutdownHook extends TestShutdownHookBase {

        @Override
        public Context getContext() {
            throw new IllegalStateException("forced getContext failure");
        }
    }

    @Test
    void stopInvokesContextBaseStopAndLogsInfo() {
        // GIVEN a concrete hook with a ContextBase attached
        TestShutdownHookBase hook = spy(new TestShutdownHookBase());
        hook.setContext(mockContextBase);
        // WHEN the protected stop() is exercised via the public delegate
        hook.invokeStop();
        // THEN the expected informational message is logged
        verify(hook).addInfo("Logback context being closed via shutdown hook");
        // AND the ContextBase's stop() method is called exactly once
        verify(mockContextBase, times(1)).stop();
    }

    @Test
    void stopDoesNotCallStopWhenContextIsNotContextBase() {
        // GIVEN a concrete hook with a generic Context (not a ContextBase) attached
        TestShutdownHookBase hook = spy(new TestShutdownHookBase());
        hook.setContext(mockContext);
        // WHEN the protected stop() is exercised via the public delegate
        hook.invokeStop();
        // THEN the expected informational message is still logged
        verify(hook).addInfo("Logback context being closed via shutdown hook");
        // AND no stop() call is attempted on the generic Context (which does not have such a method)
        verifyNoInteractions(mockContext);
    }

    @Test
    void stopLogsInfoAndSkipsWhenContextIsNull() {
        // GIVEN a concrete hook with a null context
        TestShutdownHookBase hook = spy(new TestShutdownHookBase());
        hook.setContext(null);
        // WHEN the protected stop() is invoked
        assertDoesNotThrow(hook::invokeStop);
        // THEN the shutdown message is still logged
        verify(hook).addInfo("Logback context being closed via shutdown hook");
        // AND no further interactions occur (there is no Context to stop)
    }

    @Test
    void stopPropagatesExceptionFromContextBaseStop() {
        // GIVEN a ContextBase whose stop() throws a RuntimeException
        doThrow(new RuntimeException("forced stop failure")).when(mockContextBase).stop();
        TestShutdownHookBase hook = spy(new TestShutdownHookBase());
        hook.setContext(mockContextBase);
        // WHEN the protected stop() is invoked
        RuntimeException thrown = assertThrows(RuntimeException.class, hook::invokeStop, "Expected RuntimeException to propagate");
        // THEN the exception message matches the one we forced
        assertEquals("forced stop failure", thrown.getMessage());
        // AND the informational message is logged before the exception propagates
        verify(hook).addInfo("Logback context being closed via shutdown hook");
        // AND the ContextBase.stop() was indeed called (and threw)
        verify(mockContextBase, times(1)).stop();
    }

    @Test
    void stopPropagatesExceptionFromOverriddenGetContext() {
        // GIVEN a subclass that throws an IllegalStateException from getContext()
        FaultyGetContextShutdownHook hook = spy(new FaultyGetContextShutdownHook());
        // WHEN invoking stop()
        IllegalStateException thrown = assertThrows(IllegalStateException.class, hook::invokeStop, "Expected IllegalStateException to propagate from getContext()");
        // THEN the exception message matches the forced one
        assertEquals("forced getContext failure", thrown.getMessage());
        // AND, according to the actual implementation order, addInfo is called before getContext()
        // (the method logs first, then calls getContext())
        verify(hook).addInfo("Logback context being closed via shutdown hook");
    }
}
