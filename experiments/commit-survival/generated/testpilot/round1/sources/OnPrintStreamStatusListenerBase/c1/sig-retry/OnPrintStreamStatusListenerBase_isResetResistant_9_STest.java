package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_isResetResistant_9_STest {

    @Test
    public void testIsResetResistant() {
        // Create a concrete instance of the abstract base class
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            protected void write(String msg) {
                // No‑op implementation for testing
            }

            @Override
            protected java.io.PrintStream getPrintStream() {
                // Return a dummy PrintStream; System.out is sufficient for the test
                return System.out;
            }
        };

        // By default the listener should not be reset‑resistant
        assertFalse("Default resetResistant should be false", listener.isResetResistant());

        // Enable reset‑resistance via the public setter
        listener.setResetResistant(true);

        // Verify that the flag is now true
        assertTrue("After setting, resetResistant should be true", listener.isResetResistant());
    }
}
