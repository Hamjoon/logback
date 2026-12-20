package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.io.PrintStream;

/**
 * Test for {@link OnPrintStreamStatusListenerBase#isResetResistant()}.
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

        // By default the listener should be reset‑resistant.
        assertTrue("Default resetResistant should be true", listener.isResetResistant());

        // Change the flag to false and verify.
        listener.setResetResistant(false);
        assertFalse("After setting false, resetResistant should be false", listener.isResetResistant());

        // Change it back to true and verify again.
        listener.setResetResistant(true);
        assertTrue("After setting true again, resetResistant should be true", listener.isResetResistant());
    }
}
