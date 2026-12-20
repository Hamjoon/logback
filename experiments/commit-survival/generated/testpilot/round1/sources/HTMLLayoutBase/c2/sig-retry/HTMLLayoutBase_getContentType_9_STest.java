package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Test that {@link HTMLLayoutBase#getContentType()} never returns {@code null}
 * and returns the expected HTML content type.
 */
public class HTMLLayoutBase_getContentType_9_STest {

    @Test
    public void testGetContentType() {
        // HTMLLayoutBase is abstract; provide a minimal concrete implementation
        // that only implements the abstract method(s) required for the test.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public Map<String, String> getDefaultConverterMap() {
                // The concrete implementation does not need any converters for this test.
                return new HashMap<>();
            }
        };

        String contentType = layout.getContentType();

        // The method must never return null.
        assertNotNull("Content type should not be null", contentType);

        // It must be exactly the HTML content type.  Use the constant if it exists,
        // otherwise fall back to the literal value.
        String expected = (CoreConstants.CONTENT_TYPE_HTML != null)
                ? CoreConstants.CONTENT_TYPE_HTML
                : "text/html";

        assertEquals("Unexpected content type", expected, contentType);
    }
}
