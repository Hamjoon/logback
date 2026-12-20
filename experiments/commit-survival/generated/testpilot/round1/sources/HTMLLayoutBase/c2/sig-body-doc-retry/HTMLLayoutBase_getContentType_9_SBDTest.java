package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getContentType_9_SBDTest {

    @Test
    public void testGetContentType() {
        // HTMLLayoutBase provides a concrete implementation of getContentType().
        HTMLLayoutBase layout = new HTMLLayoutBase();
        String contentType = layout.getContentType();

        // The contract of HTMLLayoutBase#getContentType() is to return "text/html".
        assertEquals("text/html", contentType);
    }
}
