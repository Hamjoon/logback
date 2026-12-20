package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayoutBase;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class HTMLLayoutBase_setTitle_7_STest {

    @Test
    public void testSetTitle() throws Exception {
        // Create an instance of HTMLLayoutBase (raw type is sufficient for the test)
        HTMLLayoutBase layout = new HTMLLayoutBase();

        // Access the private 'title' field via reflection
        Field titleField = HTMLLayoutBase.class.getDeclaredField("title");
        titleField.setAccessible(true);

        // Verify the default title is non‑null (Logback supplies a default)
        Object defaultTitle = titleField.get(layout);
        assertNotNull("Default title should not be null", defaultTitle);

        // Set a custom title and verify the field is updated
        String customTitle = "My Custom Log Title";
        layout.setTitle(customTitle);
        assertEquals("Title should be updated to the custom value", customTitle, titleField.get(layout));

        // Set the title to null and verify the field reflects the null value
        layout.setTitle(null);
        assertNull("Title should be null after setting null", titleField.get(layout));
    }
}
