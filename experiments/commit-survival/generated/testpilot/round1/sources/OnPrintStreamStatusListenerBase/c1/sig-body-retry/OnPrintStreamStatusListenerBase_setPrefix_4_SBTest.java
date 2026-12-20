package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.PrintStream;

public class OnPrintStreamStatusListenerBase_setPrefix_4_SBTest {

    // Concrete subclass that provides the required PrintStream implementation
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        @Override
        protected PrintStream getPrintStream() {
            // Use the standard output stream for the test – the actual stream is irrelevant
            return System.out;
        }
    }

    @Test
    public void testSetPrefix() {
        TestListener listener = new TestListener();

        // Verify default prefix is null
        assertNull("Default prefix should be null", listener.getPrefix());

        // Set a new prefix and verify it is stored correctly
        String expectedPrefix = "TEST-PREFIX: ";
        listener.setPrefix(expectedPrefix);
        assertEquals("Prefix should be set to the provided value", expectedPrefix, listener.getPrefix());

        // Change the prefix again to ensure mutability works
        String anotherPrefix = "[Another] ";
        listener.setPrefix(anotherPrefix);
        assertEquals("Prefix should be updated to the new value", anotherPrefix, listener.getPrefix());
    }
}
