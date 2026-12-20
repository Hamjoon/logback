package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getContentType_10_SBTest {

    @Test
    public void testGetContentType() {
        // Create an anonymous concrete subclass of LayoutBase because LayoutBase is abstract.
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test.
                return null;
            }
        };

        // Verify that the default content type is "text/plain".
        String contentType = layout.getContentType();
        assertEquals("text/plain", contentType);
    }
}
