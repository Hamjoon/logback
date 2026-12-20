package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getContentType_10_SBTest {

    @Test
    public void testGetContentType() {
        // Create a minimal concrete subclass of LayoutBase to instantiate it.
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not relevant for this test.
                return null;
            }
        };

        // Invoke the method under test.
        String contentType = layout.getContentType();

        // Verify that the default content type is "text/plain".
        assertEquals("text/plain", contentType);
    }
}
