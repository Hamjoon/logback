package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.html.HTMLLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getContentType_9_SBTest {

    @Test
    public void testGetContentType() {
        // Use the concrete HTMLLayout implementation.
        HTMLLayout layout = new HTMLLayout();

        // Provide a dummy Context – required for proper initialization.
        Context ctx = new ContextBase();
        layout.setContext(ctx);
        layout.start(); // ensure the layout is started

        String contentType = layout.getContentType();

        // Verify the expected MIME type.
        assertEquals("text/html", contentType);
        assertNotNull(contentType);
        assertTrue(contentType.contains("/"));
    }
}
