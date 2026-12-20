package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getPattern_2_SBTest {

    @Test
    public void testGetPattern() {
        // Create a concrete HTMLLayout (subclass of HTMLLayoutBase)
        HTMLLayout layout = new HTMLLayout();

        // Verify that the default pattern is non‑null (HTMLLayoutBase initializes it)
        String defaultPattern = layout.getPattern();
        assertNotNull("Default pattern should not be null", defaultPattern);

        // Set a custom pattern and verify that getPattern returns the same value
        String customPattern = "%msg %level %logger";
        layout.setPattern(customPattern);
        assertEquals("Custom pattern should be returned by getPattern()", customPattern, layout.getPattern());
    }
}
