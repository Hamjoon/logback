package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getContentType_10_STest {

    @Test
    public void testGetContentType() {
        // Create a concrete instance of the abstract LayoutBase class
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not relevant for this test
                return null;
            }
        };

        // By default the content type should be null
        assertNull("Default content type must be null", layout.getContentType());

        // Set a specific content type and verify that the getter returns it
        String expected = "text/plain";
        layout.setContentType(expected);
        assertEquals("Content type should match the value set via setContentType()", expected, layout.getContentType());
    }
}
