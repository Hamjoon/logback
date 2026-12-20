package ch.qos.logback.core.status;

import java.io.PrintStream;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Test that verifies the {@code resetResistant} flag behaviour of
 * {@link OnPrintStreamStatusListenerBase}. The abstract class requires an
 * implementation of {@code getPrintStream()}, which is provided by the
 * anonymous subclass used in the test.
 */
public class OnPrintStreamStatusListenerBase_isResetResistant_9_SBTest {

    @Test
    public void testIsResetResistant() {
        // Create a concrete instance of the abstract class via an anonymous subclass
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            public void start() {
                // no‑op for test
            }

            @Override
            public void stop() {
                // no‑op for test
            }

            @Override
            public boolean isStarted() {
                return false;
            }

            @Override
            protected PrintStream getPrintStream() {
                // Use the standard output stream for the test – any PrintStream would do.
                return System.out;
            }
        };

        // By default the listener should not be reset‑resistant
        assertThat("Default resetResistant should be false", listener.isResetResistant(), is(false));

        // Enable reset resistance and verify the getter reflects the change
        listener.setResetResistant(true);
        assertThat("After setting, resetResistant should be true", listener.isResetResistant(), is(true));
    }
}
