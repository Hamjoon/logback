package ch.qos.logback.core.html;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Test class for {@link HTMLLayoutBase#setTitle(String)}.
 */
public class HTMLLayoutBase_setTitle_7_SBTest {

    @Test
    public void testSetTitle() throws Exception {
        // Create a concrete instance of the abstract HTMLLayoutBase via an anonymous subclass.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test.
                return null;
            }

            @Override
            public Map<String, Converter<?>> getDefaultConverterMap() {
                // Provide a minimal implementation required by the abstract class.
                return new HashMap<>();
            }
        };

        // Verify the default title is null.
        Field titleField = HTMLLayoutBase.class.getDeclaredField("title");
        titleField.setAccessible(true);
        assertNull("Initial title should be null", titleField.get(layout));

        // Set a new title.
        String expectedTitle = "Test HTML Report";
        layout.setTitle(expectedTitle);

        // Retrieve the value via reflection and assert it was set correctly.
        Object actualTitle = titleField.get(layout);
        assertEquals("Title should be set to the provided value", expectedTitle, actualTitle);
    }
}
