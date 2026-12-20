package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.PrintStream;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#setResetResistant(boolean)}.
 */
public class OnPrintStreamStatusListenerBase_setResetResistant_10_SBTest {

    /**
     * Verifies that {@code setResetResistant} correctly updates the internal
     * {@code resetResistant} flag. The flag is private, so the test accesses it
     * via reflection.
     */
    @Test
    public void testSetResetResistant() throws Exception {
        // Create a concrete instance of the abstract base class.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            protected PrintStream getPrintStream() {
                // Use a dummy PrintStream that discards output.
                return new PrintStream(new ByteArrayOutputStream());
            }
        };

        // Helper to read the private field.
        Field resetResistantField = OnPrintStreamStatusListenerBase.class
                .getDeclaredField("resetResistant");
        resetResistantField.setAccessible(true);

        // Initially the flag should be false (default value).
        assertFalse("resetResistant should be false by default",
                (Boolean) resetResistantField.get(listener));

        // Set to true and verify.
        listener.setResetResistant(true);
        assertTrue("resetResistant should be true after setting to true",
                (Boolean) resetResistantField.get(listener));

        // Set back to false and verify again.
        listener.setResetResistant(false);
        assertFalse("resetResistant should be false after setting to false",
                (Boolean) resetResistantField.get(listener));
    }
}
