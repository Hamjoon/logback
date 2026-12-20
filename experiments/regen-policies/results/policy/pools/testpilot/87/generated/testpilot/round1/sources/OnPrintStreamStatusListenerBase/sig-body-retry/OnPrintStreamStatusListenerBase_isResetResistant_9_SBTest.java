package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.PrintStream;

/**
 * Test class for {@link OnPrintStreamStatusListenerBase#isResetResistant()}.
 */
public class OnPrintStreamStatusListenerBase_isResetResistant_9_SBTest {

    /**
     * Simple concrete subclass that exposes the protected constructor of
     * {@link OnPrintStreamStatusListenerBase}. The class under test does not
     * provide a public no‑arg constructor, so we need a concrete implementation
     * to instantiate it.
     *
     * <p>The original test tried to pass a {@link PrintStream} to the
     * superclass constructor, but {@code OnPrintStreamStatusListenerBase}
     * only has a no‑arg constructor and declares {@code getPrintStream()}
     * as abstract. This subclass stores the supplied {@code PrintStream}
     * and implements {@code getPrintStream()} accordingly.</p>
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private final PrintStream printStream;

        TestListener(PrintStream ps) {
            super();               // use the no‑arg constructor
            this.printStream = ps;
        }

        @Override
        protected PrintStream getPrintStream() {
            return this.printStream;
        }
    }

    @Test
    public void testIsResetResistant() {
        // Create a listener using System.out as the underlying PrintStream.
        TestListener listener = new TestListener(System.out);

        // By default the listener should not be reset‑resistant.
        assertFalse("Default resetResistant should be false", listener.isResetResistant());

        // After setting it to true, the method must reflect the change.
        listener.setResetResistant(true);
        assertTrue("resetResistant should be true after setting to true", listener.isResetResistant());

        // Setting it back to false must be reflected as well.
        listener.setResetResistant(false);
        assertFalse("resetResistant should be false after setting to false", listener.isResetResistant());
    }
}
