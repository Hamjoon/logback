package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getTitle_8_SBTest {

    @Test
    public void testGetTitle() {
        // Create a concrete instance of HTMLLayoutBase via an anonymous subclass
        HTMLLayoutBase layout = new HTMLLayoutBase() {
            // No additional implementation needed for the test
        };

        // By default the title should be the constant defined in HTMLLayoutBase
        String defaultTitle = layout.getTitle();
        assertNotNull("Default title should not be null", defaultTitle);
        // The default value in Logback's HTMLLayoutBase is "Logback"
        assertEquals("Default title should be 'Logback'", "Logback", defaultTitle);

        // Change the title using the setter and verify the getter reflects the change
        String newTitle = "My Custom Title";
        layout.setTitle(newTitle);
        assertEquals("Title after setter should match the new value", newTitle, layout.getTitle());
    }
}
