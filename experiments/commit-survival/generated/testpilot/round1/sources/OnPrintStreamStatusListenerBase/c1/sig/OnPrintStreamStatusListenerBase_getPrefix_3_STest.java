package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.PrintStream;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#getPrefix()}.
 */
public class OnPrintStreamStatusListenerBase_getPrefix_3_STest {

    /**
     * Minimal concrete implementation of the abstract base class.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        @Override
        protected PrintStream getPrintStream() {
            // Use a harmless stream; the test never writes to it.
            return System.out;
        }
    }

    @Test
    public void testGetPrefix() {
        TestListener listener = new TestListener();

        // By default the prefix is null.
        assertNull("Prefix should be null before it is set", listener.getPrefix());

        // After setting a prefix, getPrefix must return the same value.
        String expected = "TEST-PREFIX: ";
        listener.setPrefix(expected);
        assertEquals("Prefix should match the value that was set", expected, listener.getPrefix());
    }
}
