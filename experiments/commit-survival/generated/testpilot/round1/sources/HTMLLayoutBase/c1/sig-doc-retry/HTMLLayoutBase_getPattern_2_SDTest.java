package ch.qos.logback.core.html;

import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getPattern_2_SDTest {

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase} required for testing.
     * The {@code doLayout} method is not relevant for the pattern‑related tests,
     * so it simply returns an empty string.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase {
        @Override
        public String doLayout(ILoggingEvent event) {
            return "";
        }
    }

    @Test
    public void testGetPattern() {
        // Use the concrete test subclass instead of the missing HTMLLayout class
        HTMLLayoutBase layout = new TestHTMLLayout();

        // By default the pattern should be null (no conversion pattern set)
        assertNull("Pattern should be null before it is set", layout.getPattern());

        // Define a custom pattern and set it
        String customPattern = "%date %-5level %logger - %msg%n";
        layout.setPattern(customPattern);

        // Verify that getPattern returns exactly the pattern we set
        assertEquals(
                "Pattern returned by getPattern() must match the value set via setPattern()",
                customPattern,
                layout.getPattern()
        );

        // Changing the pattern should be reflected immediately
        String anotherPattern = "%thread %msg";
        layout.setPattern(anotherPattern);
        assertEquals(
                "Pattern should reflect the most recent value set",
                anotherPattern,
                layout.getPattern()
        );
    }
}
