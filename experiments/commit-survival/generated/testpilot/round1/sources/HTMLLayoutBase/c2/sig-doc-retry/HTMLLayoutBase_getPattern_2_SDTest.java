package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.classic.html.HTMLLayout;   // corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link HTMLLayoutBase#getPattern()}.
 */
public class HTMLLayoutBase_getPattern_2_SDTest {

    @Test
    public void testGetPattern() {
        // Create a concrete HTMLLayout (subclass of HTMLLayoutBase)
        HTMLLayout layout = new HTMLLayout();

        // Verify the default pattern is null (no pattern set yet)
        assertNull("Pattern should be null before it is set", layout.getPattern());

        // Prepare a mock Context – required for start() but not for getPattern()
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);

        // Set a custom conversion pattern
        String expectedPattern = "%msg%n%level";
        layout.setPattern(expectedPattern);

        // Start the layout to simulate normal lifecycle (no side‑effects on pattern)
        layout.start();

        // The getter must return exactly the pattern that was set
        assertEquals("getPattern() should return the pattern that was set via setPattern()", 
                     expectedPattern, layout.getPattern());
    }
}
