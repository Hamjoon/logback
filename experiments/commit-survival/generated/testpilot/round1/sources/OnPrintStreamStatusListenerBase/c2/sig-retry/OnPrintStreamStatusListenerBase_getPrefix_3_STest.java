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

    /**
     * Minimal concrete implementation of the abstract {@link OnPrintStreamStatusListenerBase}
     * required for testing. The {@code output} method is a no‑op because the tests only
     * exercise the prefix handling logic.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        @Override
        protected void output(String msg) {
            // No operation – we only need a concrete class for the test.
        }
    }

    @Test
    public void testGetPrefix() {
        // Use the concrete test subclass.
        OnPrintStreamStatusListenerBase listener = new TestListener();

        // Verify the default prefix (implementation may return null or an empty string).
        assertThat(listener.getPrefix(),
                Matchers.anyOf(Matchers.is(""), Matchers.nullValue()));

        // Set a custom prefix and verify that getPrefix returns the value that was set.
        String customPrefix = "MyCustomPrefix";
        listener.setPrefix(customPrefix);
        assertEquals("The prefix returned by getPrefix() should match the value set via setPrefix().",
                customPrefix, listener.getPrefix());
    }
}
