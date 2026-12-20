package ch.qos.logback.core.hook;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code stop()} method of {@link ShutdownHookBase}.
 */
public class ShutdownHookBase_stop_1_SBTest {

    /**
     * A concrete subclass that exposes {@code stop()} and captures the
     * {@code addInfo} message for verification.
     */
    private static class TestHook extends ShutdownHookBase {
        private String infoMessage;

        /** Required implementation of {@link Runnable#run()}. */
        @Override
        public void run() {
            // No‑op for this test
        }

        /** Capture the info message instead of delegating to the real logger. */
        @Override
        public void addInfo(String msg) {
            this.infoMessage = msg;
        }

        /** Exposes the protected {@code stop()} method. */
        void invokeStop() {
            super.stop();
        }

        String getInfoMessage() {
            return infoMessage;
        }
    }

    @Test
    public void testStop() {
        // Arrange: create a mock ContextBase and a TestHook instance
        ContextBase mockContext = Mockito.mock(ContextBase.class);
        TestHook hook = new TestHook();
        hook.setContext(mockContext); // provided by ContextAwareBase

        // Act: invoke the protected stop() via the public wrapper
        hook.invokeStop();

        // Assert: the hook should have called ContextBase.stop()
        Mockito.verify(mockContext, Mockito.times(1)).stop();

        // And it should have logged the expected info message
        assertEquals("Logback context being closed via shutdown hook", hook.getInfoMessage());
    }
}
