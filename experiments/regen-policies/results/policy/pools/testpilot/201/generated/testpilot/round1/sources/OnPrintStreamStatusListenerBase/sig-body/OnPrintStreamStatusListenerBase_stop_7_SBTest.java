package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_stop_7_SBTest {

    @Test
    public void testStop() {
        // Create a minimal concrete instance of the abstract base class
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            protected java.io.PrintStream getPrintStream() {
                // Use a harmless PrintStream for the test
                return System.out;
            }
        };

        // Ensure the listener is started first
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Invoke stop() and verify the internal state is cleared
        listener.stop();
        assertFalse("Listener should not be started after stop()", listener.isStarted());

        // Calling stop() again must remain safe and keep the state false
        listener.stop();
        assertFalse("Listener should stay not started after a second stop()", listener.isStarted());
    }
}
