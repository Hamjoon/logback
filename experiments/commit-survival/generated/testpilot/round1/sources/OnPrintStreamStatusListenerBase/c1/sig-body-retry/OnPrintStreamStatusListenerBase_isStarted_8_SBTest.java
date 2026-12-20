package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import org.junit.Test;

import java.io.PrintStream;

import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_isStarted_8_SBTest {

    @Test
    public void testIsStarted() {
        // Create a concrete instance of the abstract base class
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            public void addStatusEvent(Object event) {
                // No‑op for testing
            }

            @Override
            protected PrintStream getPrintStream() {
                // Use a harmless PrintStream for the test
                return System.out;
            }
        };

        // Initially the listener should not be started
        assertFalse("Listener should be not started initially", listener.isStarted());

        // After calling start(), isStarted() must return true
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // After calling stop(), isStarted() must return false again
        listener.stop();
        assertFalse("Listener should be not started after stop()", listener.isStarted());
    }
}
