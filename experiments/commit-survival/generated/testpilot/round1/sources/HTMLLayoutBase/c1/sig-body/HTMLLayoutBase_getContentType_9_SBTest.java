package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getContentType_9_SBTest {

    @Test
    public void testGetContentType() {
        // Use the concrete HTMLLayout (which extends HTMLLayoutBase) to exercise getContentType()
        HTMLLayout layout = new HTMLLayout();
        String contentType = layout.getContentType();
        assertEquals("text/html", contentType);
    }
}
