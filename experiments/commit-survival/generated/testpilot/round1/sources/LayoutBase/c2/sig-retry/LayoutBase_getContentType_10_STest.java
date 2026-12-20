package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getContentType_10_STest {

    /**
     * Concrete test implementation of {@link LayoutBase} that exposes a
     * {@code setContentType} method.  The original {@code LayoutBase} class
     * (as provided in the version used for the kata) does not expose a public
     * setter for the {@code contentType} field, therefore we add one here
     * to be able to change the value during the test.
     */
    private static class TestLayout extends LayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // Not needed for this test
            return null;
        }

        /** Expose a public setter for the protected {@code contentType} field. */
        public void setContentType(String contentType) {
            this.contentType = contentType;
        }
    }

    @Test
    public void testGetContentType() {
        // Create an instance of the concrete test subclass
        TestLayout layout = new TestLayout();

        // Verify the default content type
        assertEquals("text/plain", layout.getContentType());

        // Change the content type and verify the change is reflected
        String newContentType = "application/json";
        layout.setContentType(newContentType);
        assertEquals(newContentType, layout.getContentType());
    }
}
