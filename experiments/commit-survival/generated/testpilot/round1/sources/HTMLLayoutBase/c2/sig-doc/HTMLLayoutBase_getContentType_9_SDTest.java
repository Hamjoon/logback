package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getContentType_9_SDTest {

    @Test
    public void testGetContentType() {
        // HTMLLayout is a concrete subclass of HTMLLayoutBase, so we can use it to test the inherited method.
        HTMLLayout layout = new HTMLLayout();

        // The contract of HTMLLayoutBase#getContentType() is to return the MIME type for HTML output.
        String contentType = layout.getContentType();

        assertEquals("text/html", contentType);
    }
}
