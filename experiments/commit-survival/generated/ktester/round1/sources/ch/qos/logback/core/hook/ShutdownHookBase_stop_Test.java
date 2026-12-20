package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.InOrder;

@ExtendWith(MockitoExtension.class)
class ShutdownHookBase_stop_Test {

    /**
     * Simple concrete subclass that exposes the protected {@code stop()} method
     * and captures the messages passed to {@code addInfo(String)}.
     */
    private static class TestShutdownHook extends ShutdownHookBase {

        private final List<String> infos = new ArrayList<>();

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        /**
         * Exposes the protected {@code stop()} for testing.
         */
        public void invokeStop() {
            super.stop();
        }

        /**
         * {@link ShutdownHookBase} implements {@link Runnable} and declares an
         * abstract {@code run()} method.  For the concrete test subclass we simply
         * delegate to {@code stop()} – this mirrors the behaviour of the real
         * shutdown hook implementation.
         */
        @Override
        public void run() {
            super.stop();
        }

        public List<String> getInfos() {
            return infos;
        }
    }

    /**
     * Subclass that forces {@code getContext()} to throw a {@link RuntimeException}.
     */
    private static class GetContextExceptionHook extends TestShutdownHook {

        @Override
        public Context getContext() {
            throw new RuntimeException("forced getContext failure");
        }
    }

    /**
     * Subclass that forces {@code addInfo()} to throw a {@link RuntimeException}.
     */
    private static class AddInfoExceptionHook extends TestShutdownHook {

        @Override
        public void addInfo(String msg) {
            throw new RuntimeException("forced addInfo failure");
        }
    }

    /**
     * Custom subclass of {@link ContextBase} to verify that subclasses are handled correctly.
     */
    private static class CustomContext extends ContextBase {

        private boolean stopped = false;

        @Override
        public void stop() {
            stopped = true;
        }

        public boolean isStopped() {
            return stopped;
        }
    }

    @Test
    void stopShouldLogInfoAndStopContextWhenContextIsContextBase() {
        // given
        TestShutdownHook hook = new TestShutdownHook();
        ContextBase mockContextBase = mock(ContextBase.class);
        // ContextAwareBase provides setContext(...)
        hook.setContext(mockContextBase);
        // when
        hook.invokeStop();
        // then
        assertTrue(hook.getInfos().stream().anyMatch(msg -> msg.contains("Logback context being closed via shutdown hook")), "Expected info message was not logged");
        verify(mockContextBase, times(1)).stop();
    }

    @Test
    void stopShouldDoNothingWhenContextIsNotContextBase() {
        // given
        TestShutdownHook hook = new TestShutdownHook();
        // not a ContextBase
        Context mockContext = mock(Context.class);
        hook.setContext(mockContext);
        // when / then
        assertDoesNotThrow(hook::invokeStop, "stop() should not throw when the context is not a ContextBase");
        // No verification of stop() because the mock is not a ContextBase instance.
        // The absence of an exception is sufficient for this branch.
    }

    @Test
    void stopShouldHandleNullContextGracefully() {
        // given
        TestShutdownHook hook = new TestShutdownHook();
        // explicit null
        hook.setContext(null);
        // when / then
        assertDoesNotThrow(hook::invokeStop, "stop() must not throw when context is null");
        assertTrue(hook.getInfos().stream().anyMatch(msg -> msg.contains("Logback context being closed via shutdown hook")), "Info message should still be logged even when context is null");
    }

    @Test
    void stopShouldTreatSubclassOfContextBaseLikeContextBase() {
        // given
        TestShutdownHook hook = new TestShutdownHook();
        CustomContext customContext = spy(new CustomContext());
        hook.setContext(customContext);
        // when
        hook.invokeStop();
        // then
        assertTrue(hook.getInfos().stream().anyMatch(msg -> msg.contains("Logback context being closed via shutdown hook")), "Info message must be logged");
        assertTrue(customContext.isStopped(), "CustomContext.stop() should have been invoked");
        verify(customContext, times(1)).stop();
    }

    @Test
    void stopShouldPropagateExceptionFromContextBaseStop() {
        // given
        TestShutdownHook hook = new TestShutdownHook();
        ContextBase mockContextBase = mock(ContextBase.class);
        doThrow(new RuntimeException("stop failure")).when(mockContextBase).stop();
        hook.setContext(mockContextBase);
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, hook::invokeStop, "Exception from ContextBase.stop() must propagate");
        assertEquals("stop failure", ex.getMessage());
        // the INFO log must still be present
        assertTrue(hook.getInfos().stream().anyMatch(msg -> msg.contains("Logback context being closed via shutdown hook")), "Info message should be logged before the exception propagates");
    }

    @Test
    void stopShouldLogBeforeCallingContextStop_OrderingVerification() {
        // given
        TestShutdownHook hook = spy(new TestShutdownHook());
        ContextBase mockContextBase = mock(ContextBase.class);
        hook.setContext(mockContextBase);
        // when
        hook.invokeStop();
        // then – verify ordering
        InOrder inOrder = inOrder(hook, mockContextBase);
        inOrder.verify(hook).addInfo("Logback context being closed via shutdown hook");
        inOrder.verify(mockContextBase).stop();
    }

    @Test
    void stopShouldRecogniseMockImplementingBothContextAndContextBase() {
        // given
        TestShutdownHook hook = new TestShutdownHook();
        // Mockito creates a mock that implements ContextBase (which extends Context)
        ContextBase mockBoth = mock(ContextBase.class);
        hook.setContext(mockBoth);
        // when
        hook.invokeStop();
        // then
        assertTrue(hook.getInfos().stream().anyMatch(msg -> msg.contains("Logback context being closed via shutdown hook")), "Info message must be logged");
        verify(mockBoth, times(1)).stop();
    }

    @Test
    void stopShouldCompleteWhenContextBaseStopIsNoOp() {
        // given
        TestShutdownHook hook = new TestShutdownHook();
        // default doNothing
        ContextBase mockContextBase = mock(ContextBase.class);
        hook.setContext(mockContextBase);
        // when / then
        assertDoesNotThrow(hook::invokeStop, "stop() should succeed even if ContextBase.stop() does nothing");
        verify(mockContextBase, times(1)).stop();
        assertTrue(hook.getInfos().stream().anyMatch(msg -> msg.contains("Logback context being closed via shutdown hook")), "Info message must be logged");
    }

    @Test
    void stopShouldPropagateExceptionFromGetContext_andLogInfoFirst() {
        // given
        GetContextExceptionHook hook = new GetContextExceptionHook();
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, hook::invokeStop, "Exception from getContext() must propagate");
        assertEquals("forced getContext failure", ex.getMessage());
        // INFO must have been logged before the exception
        assertTrue(hook.getInfos().stream().anyMatch(msg -> msg.contains("Logback context being closed via shutdown hook")), "Info message should be logged before getContext() exception propagates");
    }

    @Test
    void stopShouldPropagateErrorFromGetContext_andLogInfoFirst() {
        // given
        TestShutdownHook hook = new TestShutdownHook() {

            @Override
            public Context getContext() {
                throw new AssertionError("forced error");
            }
        };
        // when / then
        AssertionError err = assertThrows(AssertionError.class, hook::invokeStop, "Error from getContext() must propagate");
        assertEquals("forced error", err.getMessage());
        // INFO must have been logged before the error propagates
        assertTrue(hook.getInfos().stream().anyMatch(msg -> msg.contains("Logback context being closed via shutdown hook")), "Info message should be logged before getContext() error propagates");
    }

    @Test
    void stopShouldPropagateExceptionFromAddInfo_andNeverCallGetContext() {
        // given
        AddInfoExceptionHook hook = new AddInfoExceptionHook();
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, hook::invokeStop, "Exception from addInfo() must propagate");
        assertEquals("forced addInfo failure", ex.getMessage());
        // getContext must never be invoked – we verify this by spying on the hook
        TestShutdownHook spyHook = spy(hook);
        // calling invokeStop again will still throw before getContext()
        assertThrows(RuntimeException.class, spyHook::invokeStop);
        verify(spyHook, never()).getContext();
    }

    @Test
    void stopShouldPropagateErrorFromAddInfo_andNeverCallGetContext() {
        // given
        TestShutdownHook hook = new TestShutdownHook() {

            @Override
            public void addInfo(String msg) {
                throw new OutOfMemoryError("forced OOME");
            }
        };
        // when / then
        OutOfMemoryError err = assertThrows(OutOfMemoryError.class, hook::invokeStop, "Error from addInfo() must propagate");
        assertEquals("forced OOME", err.getMessage());
        // getContext must never be called
        TestShutdownHook spyHook = spy(hook);
        assertThrows(OutOfMemoryError.class, spyHook::invokeStop);
        verify(spyHook, never()).getContext();
    }
}
