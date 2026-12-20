package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class LayoutBase_getContentType_10_STest {

    @Test
    public void testGetContentType() throws Exception {
        // Create a minimal concrete LayoutBase instance via an anonymous subclass
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Simple pass‑through implementation; not relevant for this test
                return event;
            }
        };

        // Verify the default content type defined by LayoutBase
        assertEquals("text/plain", layout.getContentType());

        // LayoutBase does not expose a public setter for the content type.
        // Use reflection to change the protected field directly.
        Field contentTypeField = LayoutBase.class.getDeclaredField("contentType");
        contentTypeField.setAccessible(true);
        contentTypeField.set(layout, "application/json");

        // Verify that the getter now returns the new value
        assertEquals("application/json", layout.getContentType());
    }
}
