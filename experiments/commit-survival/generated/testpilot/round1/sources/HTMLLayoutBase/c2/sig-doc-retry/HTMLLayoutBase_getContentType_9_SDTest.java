package ch.qos.logback.core.html;

import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getContentType_9_SDTest {

    /**
     * Minimal concrete subclass of {@link HTMLLayoutBase} needed to exercise the
     * inherited {@code getContentType()} method. The {@code doLayout} method is
     * irrelevant for this test, so it simply returns an empty string.
     */
    private static class DummyLayout extends HTMLLayoutBase {
        @Override
        public String doLayout(ILoggingEvent event) {
            return "";
        }
    }

    @Test
    public void testGetContentType() {
        // Use the dummy concrete implementation to invoke the inherited method.
        HTMLLayoutBase layout = new DummyLayout();

        // The contract of HTMLLayoutBase#getContentType() is to return the MIME type for HTML output.
        String contentType = layout.getContentType();

        assertEquals("text/html", contentType);
    }
}
