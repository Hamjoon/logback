package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import java.io.PrintStream;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@code stop()} method of {@link OnPrintStreamStatusListenerBase}.
 */
public class OnPrintStreamStatusListenerBase_stop_7_STest {

    /**
     * A minimal concrete implementation of {@link OnPrintStreamStatusListenerBase}
     * that allows us to exercise the lifecycle methods.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        TestListener(PrintStream ps) {
            // The field is protected in the base class.
            this.outputStream = ps;
        }

        @Override
        public void start() {
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }
    }

    @Test
    public void testStop() {
        // Arrange: create a mock PrintStream and a listener instance.
        PrintStream mockPrintStream = mock(PrintStream.class);
        TestListener listener = new TestListener(mockPrintStream);

        // Act & Assert: before start the listener must not be started.
        assertFalse("Listener should be stopped initially", ((LifeCycle) listener).isStarted());

        // Start the listener – this should set the internal started flag.
        listener.start();
        assertTrue("Listener should be started after start()", ((LifeCycle) listener).isStarted());

        // Now stop the listener.
        listener.stop();

        // Verify that the started flag has been cleared.
        assertFalse("Listener should be stopped after stop()", ((LifeCycle) listener).isStarted());

        // The stop() implementation does not interact with the PrintStream,
        // so we verify that no unexpected calls were made.
        verifyNoMoreInteractions(mockPrintStream);
    }
}
