package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getTitle_8_SBDTest {

    @Test
    public void testGetTitle() {
        // Use a concrete implementation of HTMLLayoutBase
        HTMLLayout layout = new HTMLLayout();

        // Verify the default title defined in HTMLLayoutBase
        assertEquals("Logback", layout.getTitle());

        // Change the title and verify the getter reflects the new value
        String newTitle = "My Custom Title";
        layout.setTitle(newTitle);
        assertEquals(newTitle, layout.getTitle());
    }
}
