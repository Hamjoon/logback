package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getContentType_9_STest {

    @Test
    public void testGetContentType() {
        // Create a minimal concrete instance of the abstract HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String getHeader() {
                return "";
            }

            @Override
            public String getFooter() {
                return "";
            }

            @Override
            public String getPresentationHeader() {
                return "";
            }

            @Override
            public String getPresentationFooter() {
                return "";
            }
        };

        // Verify the default content type
        assertEquals("text/html", layout.getContentType());

        // Change the content type and verify the new value is returned
        layout.setContentType("application/json");
        assertEquals("application/json", layout.getContentType());
    }
}
