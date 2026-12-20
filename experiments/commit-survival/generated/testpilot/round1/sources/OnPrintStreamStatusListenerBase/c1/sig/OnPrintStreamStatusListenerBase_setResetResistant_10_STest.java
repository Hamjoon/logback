package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.PrintStream;
import java.lang.reflect.Field;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#setResetResistant(boolean)}.
 */
public class OnPrintStreamStatusListenerBase_setResetResistant_10_STest {

    /**
     * A minimal concrete implementation of {@link OnPrintStreamStatusListenerBase}
     * required for instantiation.
     */
    private static class DummyListener extends OnPrintStreamStatusListenerBase {
        @Override
        protected PrintStream getPrintStream() {
            // Use a harmless stream; the actual output is irrelevant for this test.
            return System.out;
        }
    }

    @Test
    public void testSetResetResistant() throws Exception {
        DummyListener listener = new DummyListener();

        // By default the listener should not be reset‑resistant.
        assertFalse("Default resetResistant should be false", getResetResistantViaReflection(listener));

        // Enable reset‑resistance and verify the internal flag changes.
        listener.setResetResistant(true);
        assertTrue("resetResistant should be true after setting to true", getResetResistantViaReflection(listener));

        // Disable reset‑resistance and verify the internal flag changes back.
        listener.setResetResistant(false);
        assertFalse("resetResistant should be false after setting to false", getResetResistantViaReflection(listener));
    }

    /**
     * Retrieves the value of the private {@code resetResistant} field using reflection.
     *
     * @param listener the listener instance
     * @return the current value of {@code resetResistant}
     * @throws Exception if reflection fails
     */
    private static boolean getResetResistantViaReflection(OnPrintStreamStatusListenerBase listener) throws Exception {
        Field field = OnPrintStreamStatusListenerBase.class.getDeclaredField("resetResistant");
        field.setAccessible(true);
        return field.getBoolean(listener);
    }
}
