package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getContentType_9_STest {

    @Test
    public void testGetContentType() {
        // HTMLLayoutBase is abstract; provide a minimal concrete implementation.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override public String getHeader() { return null; }
            @Override public String getFooter() { return null; }
            @Override public String getPresentationHeader() { return null; }
            @Override public String getPresentationFooter() { return null; }
            @Override public String getPattern() { return null; }
            @Override public void setPattern(String pattern) { /* no‑op */ }
        };

        String contentType = layout.getContentType();

        // The method must never return null.
        assertNotNull("Content type should not be null", contentType);
        // It must be exactly the HTML content type defined by CoreConstants.
        assertEquals("Unexpected content type", CoreConstants.CONTENT_TYPE_HTML, contentType);
    }
}
