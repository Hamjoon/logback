package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getContentType_10_STest {

    @Test
    public void testGetContentType() {
        // Create an anonymous concrete subclass of LayoutBase
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null; // not needed for this test
            }
        };

        // Verify the default content type
        assertEquals("text/plain", layout.getContentType());

        // Change the content type and verify the change is reflected
        String newContentType = "application/json";
        layout.setContentType(newContentType);
        assertEquals(newContentType, layout.getContentType());
    }
}
