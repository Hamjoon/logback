package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_setTitle_7_STest {

    @Test
    public void testSetTitle() {
        // Use the concrete HTMLLayout (which extends HTMLLayoutBase) to exercise setTitle/getTitle
        HTMLLayout layout = new HTMLLayout();

        // Default title should be the constant defined in HTMLLayoutBase
        String defaultTitle = layout.getTitle();
        assertNotNull("Default title should not be null", defaultTitle);

        // Set a new title and verify that it is stored correctly
        String newTitle = "My Custom Log Title";
        layout.setTitle(newTitle);
        assertEquals("The title set via setTitle should be returned by getTitle", newTitle, layout.getTitle());

        // Setting the title to null should result in a null title (HTMLLayoutBase does not guard against null)
        layout.setTitle(null);
        assertNull("Title should be null after setting null", layout.getTitle());
    }
}
