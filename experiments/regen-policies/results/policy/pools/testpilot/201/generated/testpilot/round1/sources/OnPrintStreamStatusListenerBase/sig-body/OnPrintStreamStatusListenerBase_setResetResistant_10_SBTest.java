package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import java.io.PrintStream;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_setResetResistant_10_SBTest {

    /**
     * Verify that {@link OnPrintStreamStatusListenerBase#setResetResistant(boolean)} correctly
     * updates the internal {@code resetResistant} flag. The test uses reflection to read the
     * private field because the class does not expose a public accessor.
     */
    @Test
    public void testSetResetResistant() throws Exception {
        // Create a concrete instance of the abstract base class.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            protected PrintStream getPrintStream() {
                // Use a dummy PrintStream that writes to a byte array – the actual output is irrelevant.
                return new PrintStream(new ByteArrayOutputStream());
            }
        };

        // Access the private 'resetResistant' field via reflection.
        Field resetResistantField = OnPrintStreamStatusListenerBase.class
                .getDeclaredField("resetResistant");
        resetResistantField.setAccessible(true);

        // Initial state should be false (the default value defined in the class).
        assertFalse("resetResistant should be false by default",
                (boolean) resetResistantField.get(listener));

        // Set to true and verify.
        listener.setResetResistant(true);
        assertTrue("resetResistant should be true after setting to true",
                (boolean) resetResistantField.get(listener));

        // Set back to false and verify again.
        listener.setResetResistant(false);
        assertFalse("resetResistant should be false after setting to false",
                (boolean) resetResistantField.get(listener));
    }
}
