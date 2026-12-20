package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.PrintStream;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#isResetResistant()}.
 */
public class OnPrintStreamStatusListenerBase_isResetResistant_9_STest {

    @Test
    public void testIsResetResistant() {
        // Create a concrete instance of the abstract base class.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            protected PrintStream getPrintStream() {
                // Use a harmless PrintStream for the test.
                return System.out;
            }
        };

        // By default the listener should not be reset‑resistant.
        assertFalse("Default resetResistant should be false", listener.isResetResistant());

        // Enable reset resistance and verify the flag changes.
        listener.setResetResistant(true);
        assertTrue("After setting to true, resetResistant should be true", listener.isResetResistant());

        // Disable again and verify.
        listener.setResetResistant(false);
        assertFalse("After setting back to false, resetResistant should be false", listener.isResetResistant());
    }
}
