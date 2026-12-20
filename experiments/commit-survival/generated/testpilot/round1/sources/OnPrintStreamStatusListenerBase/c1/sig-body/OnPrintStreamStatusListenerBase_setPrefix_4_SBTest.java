package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_setPrefix_4_SBTest {

    // Simple concrete subclass to expose the protected `prefix` field for verification
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        String getPrefix() {
            return this.prefix;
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
