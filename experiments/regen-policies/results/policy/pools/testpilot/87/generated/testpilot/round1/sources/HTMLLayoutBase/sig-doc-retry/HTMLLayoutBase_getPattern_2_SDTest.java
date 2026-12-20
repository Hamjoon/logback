package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getPattern_2_SDTest {

    /**
     * Simple concrete subclass of {@link HTMLLayoutBase} used only for testing.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase {
        // No additional behaviour required.
    }

    @Test
    public void testGetPattern() {
        // Create a concrete instance of HTMLLayoutBase
        HTMLLayoutBase layout = new TestHTMLLayout();

        // By default the pattern should be the core default conversion pattern
        String defaultPattern = layout.getPattern();
        assertEquals(
                "Default pattern should match CoreConstants.DEFAULT_CONVERSION_PATTERN",
                CoreConstants.DEFAULT_CONVERSION_PATTERN,
                defaultPattern
        );

        // Change the pattern and verify that getPattern returns the new value
        String newPattern = "%msg %n";
        layout.setPattern(newPattern);
        assertEquals(
                "Pattern should be updated after setPattern()",
                newPattern,
                layout.getPattern()
        );
    }
}
