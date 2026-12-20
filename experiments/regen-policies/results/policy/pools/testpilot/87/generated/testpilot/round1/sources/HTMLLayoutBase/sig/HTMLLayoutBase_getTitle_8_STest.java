package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getTitle_8_STest {

    @Test
    public void testGetTitle() {
        // Create a concrete instance of HTMLLayout (which extends HTMLLayoutBase)
        HTMLLayout layout = new HTMLLayout();

        // By default the title should be the constant defined in HTMLLayoutBase
        assertEquals("Logback", layout.getTitle());

        // Change the title and verify that the getter reflects the new value
        String newTitle = "My Custom Title";
        layout.setTitle(newTitle);
        assertEquals(newTitle, layout.getTitle());
    }
}
