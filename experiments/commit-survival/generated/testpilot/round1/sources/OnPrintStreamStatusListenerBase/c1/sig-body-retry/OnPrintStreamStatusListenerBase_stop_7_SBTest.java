package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.PrintStream;

/**
 * Test that {@link OnPrintStreamStatusListenerBase#stop()} correctly clears the
 * internal started flag.
 */
public class OnPrintStreamStatusListenerBase_stop_7_SBTest {

    @Test
    public void testStop() throws Exception {
        // Create a concrete instance of the abstract base class.
        // The only abstract method is getPrintStream(); we simply return System.out.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            protected PrintStream getPrintStream() {
                return System.out;
            }
        };

        // Start the listener so that stop() has an observable effect.
        ((LifeCycle) listener).start();

        // Verify that the listener reports being started.
        assertTrue("Listener should be started before stop()", listener.isStarted());

        // Invoke the method under test.
        listener.stop();

        // After stop(), the listener must report not started.
        assertFalse("Listener should report not started after stop()", listener.isStarted());

        // Double‑check the actual field value via reflection to guard against a
        // possible overridden isStarted() implementation.
        java.lang.reflect.Field startedField = OnPrintStreamStatusListenerBase.class
                .getDeclaredField("isStarted");
        startedField.setAccessible(true);
        boolean fieldValue = startedField.getBoolean(listener);
        assertFalse("Internal isStarted field must be false after stop()", fieldValue);
    }
}
