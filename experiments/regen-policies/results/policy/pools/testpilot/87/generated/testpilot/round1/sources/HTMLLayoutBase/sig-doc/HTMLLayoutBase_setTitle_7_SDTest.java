package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class HTMLLayoutBase_setTitle_7_SDTest {

    @Test
    public void testSetTitle() throws Exception {
        // Create a concrete instance of HTMLLayoutBase (generic type can be Object)
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>();

        // Access the private 'title' field via reflection
        Field titleField = HTMLLayoutBase.class.getDeclaredField("title");
        titleField.setAccessible(true);

        // Verify the default title
        assertEquals("Logback Log Messages", titleField.get(layout));

        // Set a new title and verify
        String customTitle = "My Custom HTML Log Title";
        layout.setTitle(customTitle);
        assertEquals(customTitle, titleField.get(layout));

        // Set title to null and verify that the field becomes null
        layout.setTitle(null);
        assertNull(titleField.get(layout));
    }
}
