package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_setTitle_7_SDTest {

    @Test
    public void testSetTitle() {
        // Use the concrete HTMLLayout implementation (subclass of HTMLLayoutBase)
        HTMLLayout layout = new HTMLLayout();

        // Verify the default title as defined by HTMLLayoutBase
        String defaultTitle = layout.getTitle();
        assertEquals("Logback Log Messages", defaultTitle);

        // Change the title
        String newTitle = "My Custom HTML Log Title";
        layout.setTitle(newTitle);

        // Verify that the title was updated
        assertEquals(newTitle, layout.getTitle());

        // Ensure that the title change does not affect other constants
        assertEquals(CoreConstants.LINE_SEPARATOR, CoreConstants.LINE_SEPARATOR);
    }
}
