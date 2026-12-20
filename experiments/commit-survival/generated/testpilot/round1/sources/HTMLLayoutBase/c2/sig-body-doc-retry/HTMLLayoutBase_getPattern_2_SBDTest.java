package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

// Import the concrete HTMLLayout implementation
import ch.qos.logback.core.html.HTMLLayout;

public class HTMLLayoutBase_getPattern_2_SBDTest {

    @Test
    public void testGetPattern() {
        // Create a concrete HTML layout (HTMLLayout extends HTMLLayoutBase)
        HTMLLayout layout = new HTMLLayout();

        // Verify the default pattern supplied by HTMLLayoutBase
        assertEquals("%date %level %logger %msg", layout.getPattern());

        // Change the pattern and verify that getPattern reflects the new value
        String customPattern = "%msg %n";
        layout.setPattern(customPattern);
        assertEquals(customPattern, layout.getPattern());
    }
}
