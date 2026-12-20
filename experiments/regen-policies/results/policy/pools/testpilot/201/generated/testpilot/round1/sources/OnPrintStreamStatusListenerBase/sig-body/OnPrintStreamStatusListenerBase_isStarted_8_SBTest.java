package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_isStarted_8_SBTest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete implementation of the abstract class
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            public void addStatusEvent(Object event) {
                // No‑op for testing
            }
        };

        // Before start the listener must report not started
        assertFalse("Listener should not be started initially", listener.isStarted());

        // After start it must report started
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // After stop it must report not started again
        listener.stop();
        assertFalse("Listener should not be started after stop()", listener.isStarted());
    }
}
