package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit test for {@link HTMLLayoutBase#getContentType()}.
 */
public class HTMLLayoutBase_getContentType_9_STest {

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase} so that we can
     * instantiate it in the test. All abstract methods are implemented with
     * simple stub values – they are not relevant for the {@code getContentType}
     * behaviour we are verifying.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {
        @Override
        public String getHeaderFragment() {
            return "";
        }

        @Override
        public String getFooterFragment() {
            return "";
        }

        @Override
        public String getRowFragment(Object event) {
            return "";
        }

        @Override
        public String getTitle() {
            return "Test";
        }
    }

    @Test
    public void testGetContentType() {
        // Use the concrete stub implementation.
        HTMLLayoutBase<Object> layout = new TestHTMLLayout();

        // The method should never return null.
        String contentType = layout.getContentType();
        assertNotNull("Content type must not be null", contentType);

        // According to the Logback implementation the content type is exactly "text/html".
        assertEquals("Unexpected content type", "text/html", contentType);

        // Verify case‑insensitive match using Hamcrest for extra confidence.
        assertThat(contentType, Matchers.equalToIgnoringCase("text/html"));
    }
}
