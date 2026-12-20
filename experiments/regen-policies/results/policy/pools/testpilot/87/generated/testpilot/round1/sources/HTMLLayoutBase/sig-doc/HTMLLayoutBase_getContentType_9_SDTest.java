package ch.qos.logback.core.html;

import ch.qos.logback.classic.html.HTMLLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getContentType_9_SDTest {

    @Test
    public void testGetContentType() {
        // Use the concrete HTMLLayout which extends HTMLLayoutBase
        HTMLLayout layout = new HTMLLayout();
        // No need to start the layout for this simple query
        String contentType = layout.getContentType();

        // Verify that the content type is exactly the expected value
        assertEquals("text/html", contentType);
        // Additional sanity check: it should not be null or empty
        assertNotNull(contentType);
        assertFalse(contentType.isEmpty());
    }
}
