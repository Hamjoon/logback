package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getContentType_10_SBTest {

    @Test
    public void testGetContentType() {
        // LayoutBase is abstract, so we create an anonymous concrete subclass.
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not relevant for this test.
                return null;
            }
        };

        // Verify that the default implementation returns the expected MIME type.
        String contentType = layout.getContentType();
        assertEquals("text/plain", contentType);
    }
}
