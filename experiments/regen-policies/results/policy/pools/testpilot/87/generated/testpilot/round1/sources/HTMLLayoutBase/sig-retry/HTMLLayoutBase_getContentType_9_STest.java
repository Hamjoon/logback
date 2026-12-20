package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Test for {@link HTMLLayoutBase#getContentType()} and {@link HTMLLayoutBase#setContentType(String)}.
 * <p>
 * The abstract {@code HTMLLayoutBase} requires an implementation of {@code getDefaultConverterMap()},
 * which is provided in the anonymous subclass used for testing.
 */
public class HTMLLayoutBase_getContentType_9_STest {

    @Test
    public void testGetContentType() {
        // Create a minimal concrete subclass of the abstract HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return "";
            }

            @Override
            public String getHeader() {
                return "";
            }

            @Override
            public String getFooter() {
                return "";
            }

            // LayoutBase declares this method as abstract; a simple implementation is sufficient for the test.
            @Override
            protected Map<String, String> getDefaultConverterMap() {
                return null;
            }
        };

        // Verify the default content type (HTML) defined by HTMLLayoutBase
        assertEquals("text/html", layout.getContentType());

        // Change the content type and verify the getter reflects the new value
        String customContentType = "application/json";
        layout.setContentType(customContentType);
        assertEquals(customContentType, layout.getContentType());
    }
}
