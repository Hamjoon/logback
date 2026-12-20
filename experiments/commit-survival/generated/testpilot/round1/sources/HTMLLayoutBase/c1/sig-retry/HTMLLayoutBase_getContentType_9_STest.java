package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

public class HTMLLayoutBase_getContentType_9_STest {

    @Test
    public void testGetContentType() throws Exception {
        // Create a minimal concrete instance of the abstract HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String getHeader() {
                return "";
            }

            @Override
            public String getFooter() {
                return "";
            }

            @Override
            public String getPresentationHeader() {
                return "";
            }

            @Override
            public String getPresentationFooter() {
                return "";
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // The concrete implementation is not relevant for this test
                return Collections.emptyMap();
            }
        };

        // Verify the default content type
        assertEquals("text/html", layout.getContentType());

        // Change the content type via reflection (HTMLLayoutBase does not expose a public setter)
        Field contentTypeField = HTMLLayoutBase.class.getDeclaredField("contentType");
        contentTypeField.setAccessible(true);
        contentTypeField.set(layout, "application/json");

        // Verify the new value is returned
        assertEquals("application/json", layout.getContentType());
    }
}
