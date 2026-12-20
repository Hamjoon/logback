package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.html.HTMLLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getPattern_2_SDTest {

    @Test
    public void testGetPattern() {
        // Create a concrete HTMLLayout (subclass of HTMLLayoutBase)
        HTMLLayout layout = new HTMLLayout();

        // By default the pattern should be the core default conversion pattern
        String defaultPattern = layout.getPattern();
        assertEquals("Default pattern should match CoreConstants.DEFAULT_CONVERSION_PATTERN",
                CoreConstants.DEFAULT_CONVERSION_PATTERN, defaultPattern);

        // Change the pattern and verify that getPattern returns the new value
        String newPattern = "%msg %n";
        layout.setPattern(newPattern);
        assertEquals("Pattern should be updated after setPattern()", newPattern, layout.getPattern());
    }
}
