package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getContentType_9_STest {

    @Test
    public void testGetContentType() {
        // Create a minimal concrete subclass of the abstract HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return "";
            }

            @Override
            public String getHeader() {
                return "";
            }

            @Override
            public String getFooter() {
                return "";
            }
        };

        // Verify the default content type defined by CoreConstants
        assertEquals(CoreConstants.CONTENT_TYPE_HTML, layout.getContentType());

        // Change the content type and verify the getter reflects the new value
        String customContentType = "application/json";
        layout.setContentType(customContentType);
        assertEquals(customContentType, layout.getContentType());
    }
}
