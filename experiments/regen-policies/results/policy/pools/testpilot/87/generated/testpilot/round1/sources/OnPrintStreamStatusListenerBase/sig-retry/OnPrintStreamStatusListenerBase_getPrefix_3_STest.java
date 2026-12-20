package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.io.PrintStream;

import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_getPrefix_3_STest {

    // Minimal concrete implementation of the abstract base class
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        @Override
        public void addStatusEvent(Status status) {
            // No‑op for this test
        }

        @Override
        protected PrintStream getPrintStream() {
            // Return a simple PrintStream; System.out is sufficient for the test.
            return System.out;
        }
    }

    @Test
    public void testGetPrefix() {
        TestListener listener = new TestListener();

        // By default the prefix should be null (or empty depending on implementation)
        // The contract of getPrefix() is to return whatever was set via setPrefix().
        // We verify the default state first.
        assertNull("Default prefix should be null", listener.getPrefix());

        // Set a custom prefix and verify that getPrefix() returns the same value.
        String expectedPrefix = "TEST-PREFIX: ";
        listener.setPrefix(expectedPrefix);
        assertEquals("Prefix should match the value set via setPrefix()", expectedPrefix, listener.getPrefix());

        // Change the prefix to another value and verify again.
        String anotherPrefix = "[LOG] ";
        listener.setPrefix(anotherPrefix);
        assertEquals("Prefix should reflect the most recent set value", anotherPrefix, listener.getPrefix());
    }
}
