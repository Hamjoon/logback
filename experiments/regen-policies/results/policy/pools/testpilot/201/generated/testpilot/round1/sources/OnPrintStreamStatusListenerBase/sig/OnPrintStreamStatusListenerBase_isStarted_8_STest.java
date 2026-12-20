package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.PrintStream;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#isStarted()}.
 */
public class OnPrintStreamStatusListenerBase_isStarted_8_STest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete subclass of the abstract base class.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            protected PrintStream getPrintStream() {
                // Use a harmless PrintStream; the actual output is irrelevant for this test.
                return System.out;
            }
        };

        // Initially the listener must not be started.
        assertFalse("Listener should be not started before start()", listener.isStarted());

        // After start() it must report started.
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Calling start() again must leave the state as started (idempotent).
        listener.start();
        assertTrue("Listener should remain started after a second start()", listener.isStarted());

        // After stop() it must report not started.
        listener.stop();
        assertFalse("Listener should be not started after stop()", listener.isStarted());

        // Calling stop() again must keep the state as not started (idempotent).
        listener.stop();
        assertFalse("Listener should remain not started after a second stop()", listener.isStarted());
    }
}
