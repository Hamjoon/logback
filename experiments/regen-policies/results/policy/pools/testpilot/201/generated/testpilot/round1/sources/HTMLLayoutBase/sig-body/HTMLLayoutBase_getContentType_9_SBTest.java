package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getContentType_9_SBTest {

    @Test
    public void testGetContentType() {
        // Create a minimal concrete instance of the abstract HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test
                return null;
            }
        };

        // Verify that the content type is exactly "text/html"
        String contentType = layout.getContentType();
        assertNotNull("Content type should not be null", contentType);
        assertEquals("text/html", contentType);
    }
}
