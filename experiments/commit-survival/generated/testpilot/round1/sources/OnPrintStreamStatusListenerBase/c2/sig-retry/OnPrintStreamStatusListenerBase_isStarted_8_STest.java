package ch.qos.logback.core.status;

import java.io.PrintStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_isStarted_8_STest {

    /**
     * Concrete implementation of the abstract {@link OnPrintStreamStatusListenerBase}
     * required for testing the lifecycle methods.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        @Override
        protected PrintStream getPrintStream() {
            // Use a harmless PrintStream for the test; System.out is sufficient.
            return System.out;
        }
    }

    @Test
    public void testIsStarted() {
        // Create an instance of the concrete test listener.
        OnPrintStreamStatusListenerBase listener = new TestListener();

        // Initially the listener must not be started.
        assertFalse("Listener should be not started before start()", listener.isStarted());

        // After invoking start() the listener must report started.
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // After invoking stop() the listener must report not started again.
        listener.stop();
        assertFalse("Listener should be not started after stop()", listener.isStarted());
    }
}
