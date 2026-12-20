package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#getPrefix()}.
 */
public class OnPrintStreamStatusListenerBase_getPrefix_3_STest {

    @Test
    public void testGetPrefix() {
        // Create an instance of the class under test.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase();

        // Verify the default prefix (the implementation uses an empty string by default).
        // Accept both empty string and null to stay robust against implementation changes.
        assertThat(listener.getPrefix(),
                Matchers.anyOf(Matchers.is(""), Matchers.nullValue()));

        // Set a custom prefix and verify that getPrefix returns the value that was set.
        String customPrefix = "MyCustomPrefix";
        listener.setPrefix(customPrefix);
        assertEquals("The prefix returned by getPrefix() should match the value set via setPrefix().",
                customPrefix, listener.getPrefix());
    }
}
