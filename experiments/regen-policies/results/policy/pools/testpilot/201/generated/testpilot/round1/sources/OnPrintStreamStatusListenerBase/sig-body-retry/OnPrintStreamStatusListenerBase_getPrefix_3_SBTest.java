package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.PrintStream;

public class OnPrintStreamStatusListenerBase_getPrefix_3_SBTest {

    // Minimal concrete implementation of the abstract base class
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        @Override
        public void addStatusEvent(Status status) {
            // No‑op for testing
        }

        @Override
        protected PrintStream getPrintStream() {
            // Use System.out as a simple PrintStream implementation for the test
            return System.out;
        }
    }

    @Test
    public void testGetPrefix() {
        // Verify default prefix is null
        TestListener listener = new TestListener();
        assertNull("Default prefix should be null", listener.getPrefix());

        // Set a custom prefix and verify it is returned correctly
        String expectedPrefix = "myCustomPrefix";
        listener.setPrefix(expectedPrefix);
        assertEquals("The prefix returned by getPrefix() should match the value set via setPrefix()",
                     expectedPrefix, listener.getPrefix());
    }
}
