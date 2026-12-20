package ch.qos.logback.core.status;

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
 * Tests for {@link OnPrintStreamStatusListenerBase#isResetResistant()}.
 */
public class OnPrintStreamStatusListenerBase_isResetResistant_9_STest {

    @Test
    public void testIsResetResistant() {
        // Create a concrete instance of the abstract base class.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            protected PrintStream getPrintStream() {
                // For the purpose of this test the actual stream is irrelevant.
                return System.out;
            }
        };

        // By default the listener should not be reset‑resistant.
        assertThat("Default reset‑resistant flag should be false", listener.isResetResistant(),
                Matchers.is(false));

        // Enable reset‑resistance and verify the flag changes accordingly.
        listener.setResetResistant(true);
        assertThat("After setting, reset‑resistant flag should be true", listener.isResetResistant(),
                Matchers.is(true));

        // Disable again and verify.
        listener.setResetResistant(false);
        assertThat("After clearing, reset‑resistant flag should be false again", listener.isResetResistant(),
                Matchers.is(false));
    }
}
