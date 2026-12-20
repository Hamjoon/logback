package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link HTMLLayoutBase#setTitle(String)}.
 */
public class HTMLLayoutBase_setTitle_7_SBDTest {

    @Test
    public void testSetTitle() throws Exception {
        // Create a concrete instance of the abstract HTMLLayoutBase via an anonymous subclass
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            // No additional behaviour needed for the test
        };

        // Access the private 'title' field via reflection
        Field titleField = HTMLLayoutBase.class.getDeclaredField("title");
        titleField.setAccessible(true);

        // Verify the default title as defined in HTMLLayoutBase
        String defaultTitle = (String) titleField.get(layout);
        assertEquals("Logback Log Messages", defaultTitle);

        // Set a new title and verify that the field is updated accordingly
        String newTitle = "My Custom HTML Log Title";
        layout.setTitle(newTitle);
        String afterSetTitle = (String) titleField.get(layout);
        assertEquals(newTitle, afterSetTitle);
    }
}
