package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayoutBase;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class HTMLLayoutBase_setTitle_7_SBTest {

    @Test
    public void testSetTitle() throws Exception {
        // Create a minimal concrete instance of the abstract HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null; // not relevant for this test
            }
        };

        // Set a non‑null title and verify the internal field is updated
        String firstTitle = "My Test Title";
        layout.setTitle(firstTitle);
        Field titleField = HTMLLayoutBase.class.getDeclaredField("title");
        titleField.setAccessible(true);
        assertEquals(firstTitle, titleField.get(layout));

        // Set a null title and verify the internal field becomes null
        layout.setTitle(null);
        assertNull(titleField.get(layout));
    }
}
