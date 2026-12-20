package ch.qos.logback.core.html;

import java.util.Collections;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getTitle_8_SDTest {

    @Test
    public void testGetTitle() {
        // HTMLLayoutBase is abstract, so we create an anonymous concrete subclass.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // The actual layout content is irrelevant for this test.
                return "";
            }

            @Override
            public Map<String, String> getDefaultConverterMap() {
                // Provide a minimal (empty) converter map – the concrete content is not
                // needed for the title‑related test.
                return Collections.emptyMap();
            }
        };

        // 1. Verify that the default title is non‑null (the concrete default value is
        //    defined inside HTMLLayoutBase and may change across versions).
        assertNotNull("The default title should not be null", layout.getTitle());

        // 2. Set a custom title and verify that getTitle() returns the value that was set.
        String customTitle = "My Custom Log Title";
        layout.setTitle(customTitle);
        assertEquals("The title returned by getTitle() should match the value set via setTitle()",
                     customTitle, layout.getTitle());
    }
}
