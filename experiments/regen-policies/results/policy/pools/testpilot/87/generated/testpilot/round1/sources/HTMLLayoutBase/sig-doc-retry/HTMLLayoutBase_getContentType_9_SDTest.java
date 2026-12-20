package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getContentType_9_SDTest {

    @Test
    public void testGetContentType() {
        // Create a minimal concrete instance of HTMLLayoutBase via an anonymous subclass.
        // Only the abstract doLayout method needs to be implemented for the test.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // The actual layout content is irrelevant for this test.
                return "";
            }
        };

        // Query the content type.
        String contentType = layout.getContentType();

        // Verify that the content type matches the expected value.
        assertEquals("text/html", contentType);
        // Additional sanity checks.
        assertNotNull(contentType);
        assertFalse(contentType.isEmpty());
    }
}
