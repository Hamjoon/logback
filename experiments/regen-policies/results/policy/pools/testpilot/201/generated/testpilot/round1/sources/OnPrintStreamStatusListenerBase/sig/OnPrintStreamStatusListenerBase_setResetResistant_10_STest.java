package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_setResetResistant_10_STest {

    @Test
    public void testSetResetResistant() {
        // Create a concrete instance of the abstract base class
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            protected void write(String msg) {
                // No‑op for testing
            }
        };

        // Verify the default value is false
        assertFalse("Default resetResistant should be false", listener.isResetResistant());

        // Set to true and verify
        listener.setResetResistant(true);
        assertTrue("resetResistant should be true after setting true", listener.isResetResistant());

        // Set back to false and verify
        listener.setResetResistant(false);
        assertFalse("resetResistant should be false after setting false", listener.isResetResistant());
    }
}
