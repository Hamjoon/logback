package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#setResetResistant(boolean)}.
 */
public class OnPrintStreamStatusListenerBase_setResetResistant_10_STest {

    @Test
    public void testSetResetResistant() {
        // Create a minimal concrete instance of the abstract base class.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            protected java.io.PrintStream getPrintStream() {
                // Use a harmless PrintStream for the test.
                return System.out;
            }
        };

        // Verify the default value is false.
        assertThat("Default resetResistant should be false", listener.isResetResistant(), is(false));

        // Set to true and verify.
        listener.setResetResistant(true);
        assertThat("resetResistant should be true after setting to true", listener.isResetResistant(), is(true));

        // Set back to false and verify.
        listener.setResetResistant(false);
        assertThat("resetResistant should be false after setting to false", listener.isResetResistant(), is(false));
    }
}
