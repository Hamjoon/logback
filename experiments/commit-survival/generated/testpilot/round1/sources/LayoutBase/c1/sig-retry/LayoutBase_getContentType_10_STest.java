package ch.qos.logback.core;

import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getContentType_10_STest {

    /**
     * Concrete subclass of {@link LayoutBase} that exposes a setter for the
     * {@code contentType} property. The original {@code LayoutBase} class only
     * provides a getter, so we need a subclass to be able to set the value
     * during the test.
     */
    private static class TestLayout extends LayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // Not relevant for this test
            return null;
        }

        /** Setter used only by the test to manipulate the protected field. */
        public void setContentType(String contentType) {
            this.contentType = contentType; // 'contentType' is protected in LayoutBase
        }
    }

    @Test
    public void testGetContentType() {
        // Create a concrete instance of the test subclass
        TestLayout layout = new TestLayout();

        // By default the content type should be null
        assertNull("Default content type must be null", layout.getContentType());

        // Set a specific content type and verify that the getter returns it
        String expected = "text/plain";
        layout.setContentType(expected);
        assertEquals("Content type should match the value set via setContentType()",
                     expected, layout.getContentType());
    }
}
