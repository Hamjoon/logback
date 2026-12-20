package ch.qos.logback.core.status;

import org.junit.Test;
import java.io.PrintStream;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_isStarted_8_SBTest {

    @Test
    public void testIsStarted() {
        // Provide a concrete implementation of the abstract method getPrintStream()
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            protected PrintStream getPrintStream() {
                // Use System.out for the test – the actual stream is irrelevant for the start/stop logic
                return System.out;
            }
        };

        // 1. Initially the listener must not be started.
        assertFalse("Listener should be not started before start()", listener.isStarted());

        // 2. After a start() call it must report started.
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // 3. A second start() must leave the state unchanged (still started).
        listener.start();
        assertTrue("Listener should remain started after a second start()", listener.isStarted());

        // 4. After a stop() call it must report not started.
        listener.stop();
        assertFalse("Listener should be not started after stop()", listener.isStarted());

        // 5. A second stop() must leave the state unchanged (still not started).
        listener.stop();
        assertFalse("Listener should remain not started after a second stop()", listener.isStarted());
    }
}
