package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayoutBase;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getContentType_9_SBTest {

    @Test
    public void testGetContentType() {
        // HTMLLayoutBase is abstract; we provide a minimal concrete implementation
        HTMLLayoutBase layout = new HTMLLayoutBase() {
            @Override
            public String doLayout(ILoggingEvent event) {
                // No actual layout needed for this test
                return "";
            }
        };

        String contentType = layout.getContentType();
        assertEquals("text/html", contentType);
    }
}
