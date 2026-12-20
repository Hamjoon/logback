package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_setTitle_7_SBDTest {

    @Test
    public void testSetTitle() {
        // Create a minimal concrete instance of the abstract HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String getContentType() {
                return "text/html";
            }

            @Override
            public String doLayout(Object event) {
                return "";
            }
        };

        // Verify the default title as defined in HTMLLayoutBase
        assertEquals("Logback Log Messages", layout.getTitle());

        // Change the title and verify the new value is stored
        String newTitle = "My Custom HTML Log Title";
        layout.setTitle(newTitle);
        assertEquals(newTitle, layout.getTitle());

        // Setting the title to null should result in a null title
        layout.setTitle(null);
        assertNull(layout.getTitle());
    }
}
