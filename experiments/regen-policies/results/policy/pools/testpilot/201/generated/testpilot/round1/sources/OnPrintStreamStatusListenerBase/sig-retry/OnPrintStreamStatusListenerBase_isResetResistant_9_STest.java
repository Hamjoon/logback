package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link OnPrintStreamStatusListenerBase#isResetResistant()}.
 *
 * The default value of {@code resetResistant} in the current Logback version is {@code false},
 * therefore the test asserts this initial state and then verifies that the setter works
 * correctly for both {@code true} and {@code false} values.
 */
public class OnPrintStreamStatusListenerBase_isResetResistant_9_STest {

    @Test
    public void testIsResetResistant() {
        // Create a concrete instance of the abstract base class.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            protected java.io.PrintStream getPrintStream() {
                // Use a harmless PrintStream for the test.
                return System.out;
            }
        };

        // By default the listener should NOT be reset‑resistant (default is false).
        assertFalse("Default resetResistant should be false", listener.isResetResistant());

        // Change the flag to true and verify.
        listener.setResetResistant(true);
        assertTrue("After setting true, resetResistant should be true", listener.isResetResistant());

        // Change it back to false and verify again.
        listener.setResetResistant(false);
        assertFalse("After setting false again, resetResistant should be false", listener.isResetResistant());
    }
}
