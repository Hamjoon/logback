package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_isStarted_8_STest {

    @Test
    public void testIsStarted() {
        // Create an instance of the class under test.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase();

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
