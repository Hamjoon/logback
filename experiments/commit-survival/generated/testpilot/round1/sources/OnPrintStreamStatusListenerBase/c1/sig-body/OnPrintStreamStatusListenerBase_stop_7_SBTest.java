package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_stop_7_SBTest {

    @Test
    public void testStop() throws Exception {
        // Create a concrete instance of the (potentially abstract) base class.
        // If the class is abstract, the anonymous subclass provides the minimal
        // implementation required for instantiation.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            // No additional behaviour needed for this test.
        };

        // Ensure the listener is started so that stop() has an observable effect.
        // LifeCycle defines start()/isStarted(); if start() does nothing we
        // explicitly set the internal flag via reflection.
        if (listener instanceof LifeCycle) {
            ((LifeCycle) listener).start();
        } else {
            // Fallback: set the private/protected field directly.
            java.lang.reflect.Field startedField = OnPrintStreamStatusListenerBase.class
                    .getDeclaredField("isStarted");
            startedField.setAccessible(true);
            startedField.setBoolean(listener, true);
        }

        // Verify that the listener reports being started.
        assertTrue("Listener should be started before stop()", listener.isStarted());

        // Invoke the method under test.
        listener.stop();

        // After stop(), the internal started flag must be false.
        assertFalse("Listener should report not started after stop()", listener.isStarted());

        // Additionally, double‑check the actual field value via reflection to guard
        // against a possible overridden isStarted() implementation.
        java.lang.reflect.Field startedField = OnPrintStreamStatusListenerBase.class
                .getDeclaredField("isStarted");
        startedField.setAccessible(true);
        boolean fieldValue = startedField.getBoolean(listener);
        assertFalse("Internal isStarted field must be false after stop()", fieldValue);
    }
}
