package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.html.HTMLLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getTitle_8_STest {

    @Test
    public void testGetTitle() {
        // Create a concrete HTML layout (HTMLLayout extends HTMLLayoutBase)
        HTMLLayout layout = new HTMLLayout();

        // The default title defined in HTMLLayoutBase is "Logback"
        assertEquals("Default title should be 'Logback'", "Logback", layout.getTitle());

        // Change the title and verify the getter reflects the new value
        String newTitle = "My Custom Title";
        layout.setTitle(newTitle);
        assertEquals("Title should be updated to the new value", newTitle, layout.getTitle());
    }
}
