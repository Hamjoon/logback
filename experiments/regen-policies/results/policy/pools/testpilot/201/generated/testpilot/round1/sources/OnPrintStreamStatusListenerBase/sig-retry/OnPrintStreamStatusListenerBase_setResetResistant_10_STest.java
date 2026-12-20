package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.PrintStream;
import java.io.ByteArrayOutputStream;

public class OnPrintStreamStatusListenerBase_setResetResistant_10_STest {

    @Test
    public void testSetResetResistant() {
        // Create a concrete instance of the abstract base class,
        // providing implementations for the abstract methods.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            private final PrintStream ps = new PrintStream(new ByteArrayOutputStream());

            @Override
            protected void write(String msg) {
                // No‑op for testing
            }

            @Override
            protected PrintStream getPrintStream() {
                return ps;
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
