package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ShutdownHookBase_stop_Test {

    // spy of the concrete class
    private TestShutdownHook hook;

    // ContextBase mock – stop() should be invoked
    private ContextBase mockContextBase;

    // generic Context mock – stop() must NOT be invoked
    private Context mockContext;

    /**
     * Concrete class used for testing the protected {@code stop()} implementation.
     *
     * <p>We override {@code addInfo(String)} to avoid any interaction with the
     * {@link Context} instance (the default implementation adds a status to the
     * context). The method is still public so Mockito can verify that it was
     * invoked.</p>
     */
    private static class TestShutdownHook extends ShutdownHookBase {

        @Override
        public void run() {
            // The default behaviour of a shutdown hook is to stop the context.
            stop();
        }

        @Override
        public void addInfo(String msg) {
            // No‑op implementation – prevents interaction with the generic Context mock.
            // The call is still recorded by the Mockito spy, satisfying the verification
            // in the test suite.
        }
    }

    /**
     * Subclass that forces {@code getContext()} to throw a {@link NullPointerException}.
     */
    private static class GetContextExceptionHook extends ShutdownHookBase {

        @Override
        public Context getContext() {
            throw new NullPointerException("forced NPE from getContext()");
        }

        @Override
        public void run() {
            stop();
        }
    }

    /**
     * Subclass that forces {@code addInfo(String)} to throw an {@link IllegalStateException}.
     */
    private static class AddInfoExceptionHook extends ShutdownHookBase {

        @Override
        public void run() {
            stop();
        }

        @Override
        public void addInfo(String msg) {
            // Must keep the same (public) visibility as in ContextAware.
            throw new IllegalStateException("forced ISE from addInfo()");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for each test so that interactions can be verified independently.
        hook = spy(new TestShutdownHook());
        // Mocks for the two different context scenarios.
        mockContextBase = mock(ContextBase.class);
        mockContext = mock(Context.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy and mocks to avoid cross‑test contamination.
        reset(hook, mockContextBase, mockContext);
    }

    @Test
    void stopInvokesContextBaseStopAndLogsInfo() {
        // GIVEN: the hook is associated with a ContextBase instance.
        hook.setContext(mockContextBase);
        // WHEN: the protected stop() method is executed.
        hook.stop();
        // THEN: the context's stop() method must be called exactly once.
        verify(mockContextBase, times(1)).stop();
        // AND: an informational message about shutdown must be logged.
        verify(hook, times(1)).addInfo("Logback context being closed via shutdown hook");
    }

    @Test
    void stopDoesNotCallStopWhenContextIsNotContextBase() {
        // GIVEN: the hook is associated with a generic Context (not a ContextBase).
        hook.setContext(mockContext);
        // WHEN: the protected stop() method is executed.
        hook.stop();
        // THEN: no attempt to stop the context should be made.
        // Context does not have a stop() method, just ensure nothing is called.
        verifyNoInteractions(mockContext);
        // AND: the same informational message must still be logged.
        verify(hook, times(1)).addInfo("Logback context being closed via shutdown hook");
    }

    @Test
    void stopHandlesNullContextGracefully() {
        // GIVEN: the hook's context is explicitly set to {@code null}.
        hook.setContext(null);
        // WHEN: stop() is invoked – it should not throw any exception.
        assertDoesNotThrow(() -> hook.stop());
        // THEN: the shutdown message is still logged.
        verify(hook, times(1)).addInfo("Logback context being closed via shutdown hook");
        // No further interactions are possible because the context is null.
    }

    @Test
    void stopPropagatesExceptionFromGetContext() {
        // GIVEN: a subclass whose getContext() throws NPE.
        GetContextExceptionHook exceptionHook = spy(new GetContextExceptionHook());
        // WHEN / THEN: the NPE is propagated and the shutdown message is still logged
        // (addInfo is executed before getContext()).
        NullPointerException thrown = assertThrows(NullPointerException.class, exceptionHook::stop, "Expected stop() to propagate NullPointerException from getContext()");
        assertEquals("forced NPE from getContext()", thrown.getMessage());
        // Verify that the info message was logged before the exception escaped.
        verify(exceptionHook, times(1)).addInfo("Logback context being closed via shutdown hook");
    }

    @Test
    void stopPropagatesExceptionFromContextBaseStop() {
        // GIVEN: a ContextBase whose stop() method throws IllegalStateException.
        doThrow(new IllegalStateException("forced ISE from ContextBase.stop()")).when(mockContextBase).stop();
        hook.setContext(mockContextBase);
        // WHEN / THEN: the IllegalStateException is propagated.
        IllegalStateException thrown = assertThrows(IllegalStateException.class, hook::stop, "Expected stop() to propagate IllegalStateException from ContextBase.stop()");
        assertEquals("forced ISE from ContextBase.stop()", thrown.getMessage());
        // The shutdown message must have been logged before the exception escaped.
        verify(hook, times(1)).addInfo("Logback context being closed via shutdown hook");
        // Verify that stop() was indeed attempted.
        verify(mockContextBase, times(1)).stop();
    }

    @Test
    void stopPropagatesExceptionFromAddInfo() {
        // GIVEN: a subclass whose addInfo(String) throws IllegalStateException.
        AddInfoExceptionHook exceptionHook = spy(new AddInfoExceptionHook());
        // WHEN / THEN: the IllegalStateException is propagated and getContext() is never called.
        IllegalStateException thrown = assertThrows(IllegalStateException.class, exceptionHook::stop, "Expected stop() to propagate IllegalStateException from addInfo()");
        assertEquals("forced ISE from addInfo()", thrown.getMessage());
        // Verify that getContext() was never invoked because the exception occurred first.
        verify(exceptionHook, never()).getContext();
    }
}
