package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getContentType_9_SBTest {

    @Test
    public void testGetContentType() {
        // Use a concrete subclass of HTMLLayoutBase to be able to instantiate it.
        HTMLLayout layout = new HTMLLayout();
        // A Context is required for proper initialization, although getContentType()
        // does not depend on it. Supplying a dummy Context keeps the object well‑formed.
        Context ctx = new ContextBase();
        layout.setContext(ctx);
        layout.start(); // ensure the layout is started (good practice for Logback components)

        String contentType = layout.getContentType();

        // Verify that the method returns the expected MIME type.
        assertEquals("text/html", contentType);
        // Additional sanity checks.
        assertNotNull(contentType);
        assertTrue(contentType.contains("/"));
    }
}
