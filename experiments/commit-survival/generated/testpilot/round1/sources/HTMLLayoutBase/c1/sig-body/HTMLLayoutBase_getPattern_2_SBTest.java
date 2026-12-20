package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getPattern_2_SBTest {

    @Test
    public void testGetPattern() {
        // Arrange: create a concrete HTMLLayout (subclass of HTMLLayoutBase)
        HTMLLayout layout = new HTMLLayout();

        // Act & Assert: default pattern should be null
        assertNull("Pattern should be null before it is set", layout.getPattern());

        // Set a specific pattern
        String expectedPattern = "%d{HH:mm:ss.SSS} %-5level %logger - %msg%n";
        layout.setPattern(expectedPattern);

        // Verify that getPattern returns the value we just set
        assertEquals("getPattern should return the pattern that was set",
                     expectedPattern, layout.getPattern());
    }
}
