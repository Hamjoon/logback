package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.io.PrintStream;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#setResetResistant(boolean)}.
 */
public class OnPrintStreamStatusListenerBase_setResetResistant_10_SBTest {

    @Test
    public void testSetResetResistant() throws Exception {
        // Create a minimal concrete instance of the abstract base class.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            protected void append(String s) {
                // No‑op implementation for testing.
            }

            @Override
            protected PrintStream getPrintStream() {
                // Return a dummy PrintStream; System.out is sufficient for the test.
                return System.out;
            }
        };

        // Use reflection to obtain the private field that stores the flag.
        Field resetResistantField = OnPrintStreamStatusListenerBase.class
                .getDeclaredField("resetResistant");
        resetResistantField.setAccessible(true);

        // Default value should be false (as per Logback's source).
        assertFalse("resetResistant should be false by default",
                (boolean) resetResistantField.get(listener));

        // Set to true and verify.
        listener.setResetResistant(true);
        assertTrue("resetResistant should be true after setResetResistant(true)",
                (boolean) resetResistantField.get(listener));

        // Set back to false and verify again.
        listener.setResetResistant(false);
        assertFalse("resetResistant should be false after setResetResistant(false)",
                (boolean) resetResistantField.get(listener));
    }
}
