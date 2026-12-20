package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link HTMLLayoutBase#setTitle(String)}.
 */
public class HTMLLayoutBase_setTitle_7_SBDTest {

    @Test
    public void testSetTitle() throws Exception {
        // Create a concrete instance of the abstract HTMLLayoutBase via an anonymous subclass
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public Map<String, String> getDefaultConverterMap() {
                // For the purpose of this test an empty map is sufficient
                return new HashMap<>();
            }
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
