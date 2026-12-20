package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import java.io.PrintStream;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OnPrintStreamStatusListenerBase_stop_7_STest {

    /**
     * Verifies that {@link OnPrintStreamStatusListenerBase#stop()} clears the
     * internal state: the listener is no longer started and the {@code out}
     * {@link PrintStream} reference is set to {@code null}.
     */
    @Test
    public void testStop() {
        // Arrange – create a mock PrintStream and a concrete listener that returns it.
        PrintStream mockPrintStream = mock(PrintStream.class);
        TestListener listener = new TestListener(mockPrintStream);

        // Act – start the listener (which should assign the mock PrintStream) and then stop it.
        listener.start();

        // Pre‑condition checks: the listener must be started and hold the mock PrintStream.
        assertTrue("Listener should be started after start()", listener.isStarted());
        assertNotNull("PrintStream should be assigned after start()", listener.getOut());

        // Now stop the listener.
        listener.stop();

        // Assert – after stop the listener must report not started and the PrintStream cleared.
        assertFalse("Listener should not be started after stop()", listener.isStarted());
        assertNull("PrintStream reference should be cleared after stop()", listener.getOut());

        // Verify that no further interaction with the mock occurs after stop().
        verifyNoMoreInteractions(mockPrintStream);
    }

    /**
     * Minimal concrete implementation of {@link OnPrintStreamStatusListenerBase}
     * exposing the protected {@code out} field for verification via reflection.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private final PrintStream suppliedPrintStream;

        TestListener(PrintStream suppliedPrintStream) {
            this.suppliedPrintStream = suppliedPrintStream;
        }

        @Override
        protected PrintStream getPrintStream() {
            return suppliedPrintStream;
        }

        /**
         * Retrieves the {@code out} field from the superclass using reflection.
         *
         * @return the current {@link PrintStream} stored in the base class, or {@code null}
         *         if it has been cleared.
         */
        PrintStream getOut() {
            try {
                Field outField = OnPrintStreamStatusListenerBase.class.getDeclaredField("out");
                outField.setAccessible(true);
                return (PrintStream) outField.get(this);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException("Unable to access 'out' field", e);
            }
        }
    }
}
