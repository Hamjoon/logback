package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#setResetResistant(boolean)}.
 */
public class OnPrintStreamStatusListenerBase_setResetResistant_10_SBTest {

    /**
     * A minimal concrete implementation of {@link OnPrintStreamStatusListenerBase}
     * that supplies a dummy {@link PrintStream}. This allows us to instantiate the
     * abstract class and exercise its {@code setResetResistant} method.
     */
    private static class DummyListener extends OnPrintStreamStatusListenerBase {
        private final PrintStream dummyPrintStream;

        DummyListener() {
            // Use a PrintStream that writes to a byte array – we never read it,
            // we just need a non‑null instance.
            this.dummyPrintStream = new PrintStream(new ByteArrayOutputStream());
        }

        @Override
        protected PrintStream getPrintStream() {
            return dummyPrintStream;
        }
    }

    @Test
    public void testSetResetResistant() {
        DummyListener listener = new DummyListener();

        // By default the listener should not be reset‑resistant.
        assertThat("Default resetResistant should be false", listener.isResetResistant(), is(false));

        // Enable reset resistance and verify.
        listener.setResetResistant(true);
        assertThat("After setting true, resetResistant should be true", listener.isResetResistant(), is(true));

        // Disable reset resistance again and verify.
        listener.setResetResistant(false);
        assertThat("After setting false, resetResistant should be false", listener.isResetResistant(), is(false));
    }
}
