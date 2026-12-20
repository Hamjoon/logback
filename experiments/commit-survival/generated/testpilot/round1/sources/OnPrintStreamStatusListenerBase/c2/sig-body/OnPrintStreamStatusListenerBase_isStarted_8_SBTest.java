package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import java.io.PrintStream;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_isStarted_8_SBTest {

    @Test
    public void testIsStarted() {
        // Create a concrete instance of the abstract base class
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            protected PrintStream getPrintStream() {
                // Use a harmless PrintStream for the test
                return System.out;
            }
        };

        // Initially the listener must not be started
        assertFalse("Listener should be not started before start()", listener.isStarted());

        // After invoking start(), the listener should report started
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // After invoking stop(), the listener should report not started again
        listener.stop();
        assertFalse("Listener should be not started after stop()", listener.isStarted());
    }
}
