package ch.qos.logback.core.html;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class HTMLLayoutBase_setTitle_7_SBDTest {

    @Test
    public void testSetTitle() throws Exception {
        // Create a minimal concrete instance of the abstract HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // No actual formatting needed for this test
                return "";
            }
        };

        // Access the private 'title' field via reflection
        Field titleField = HTMLLayoutBase.class.getDeclaredField("title");
        titleField.setAccessible(true);

        // Verify the default title as defined by Logback
        String defaultTitle = (String) titleField.get(layout);
        assertEquals("Logback Log Messages", defaultTitle);

        // Change the title using the public setter
        String newTitle = "My Custom Title";
        layout.setTitle(newTitle);

        // Verify that the title field was updated
        String updatedTitle = (String) titleField.get(layout);
        assertEquals(newTitle, updatedTitle);
    }
}
