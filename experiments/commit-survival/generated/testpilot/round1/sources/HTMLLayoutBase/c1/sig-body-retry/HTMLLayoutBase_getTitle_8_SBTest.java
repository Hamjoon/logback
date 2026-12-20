package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link HTMLLayoutBase#getTitle()}.
 */
public class HTMLLayoutBase_getTitle_8_SBTest {

    @Test
    public void testGetTitle() {
        // Use a real concrete implementation instead of a mock.
        // The concrete class initialises the default title in its constructor.
        HTMLLayout layout = new HTMLLayout();

        // Verify that the default title is not null (the implementation defines a default).
        assertNotNull("Default title should not be null", layout.getTitle());

        // Change the title and verify that the getter returns the new value.
        String newTitle = "My Custom HTML Log Title";
        layout.setTitle(newTitle);
        assertEquals("Getter should return the title set via setter", newTitle, layout.getTitle());
    }
}
