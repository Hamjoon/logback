package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getContentType_9_SBDTest {

    @Test
    public void testGetContentType() {
        // Use the concrete HTMLLayout which inherits the implementation from HTMLLayoutBase
        HTMLLayout layout = new HTMLLayout();
        // Verify that the content type reported by the layout matches the expected value
        assertEquals("text/html", layout.getContentType());
    }
}
