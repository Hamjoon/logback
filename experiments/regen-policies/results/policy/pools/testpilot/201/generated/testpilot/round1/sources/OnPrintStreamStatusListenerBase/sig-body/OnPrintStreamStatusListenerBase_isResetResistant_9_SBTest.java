package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.status.StatusEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_isResetResistant_9_SBTest {

    @Test
    public void testIsResetResistant() {
        // Create a concrete instance of the abstract base class via an anonymous subclass.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            public void addStatusEvent(StatusEvent event) {
                // No‑op implementation for testing purposes.
            }
        };

        // By default the listener should not be reset‑resistant.
        assertFalse("Default resetResistant should be false", listener.isResetResistant());

        // Enable reset‑resistance and verify the getter reflects the change.
        listener.setResetResistant(true);
        assertTrue("After setting, resetResistant should be true", listener.isResetResistant());

        // Disable again and verify.
        listener.setResetResistant(false);
        assertFalse("After resetting, resetResistant should be false again", listener.isResetResistant());
    }
}
