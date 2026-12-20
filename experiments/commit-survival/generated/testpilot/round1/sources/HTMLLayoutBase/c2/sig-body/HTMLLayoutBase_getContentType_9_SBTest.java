package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link HTMLLayoutBase#getContentType()}.
 */
public class HTMLLayoutBase_getContentType_9_SBTest {

    @Test
    public void testGetContentType() {
        // Create a mock that calls real methods so we can invoke the concrete implementation
        HTMLLayoutBase<?> layout = Mockito.mock(HTMLLayoutBase.class, Mockito.CALLS_REAL_METHODS);

        // Verify that the content type is exactly "text/html"
        String contentType = layout.getContentType();
        assertEquals("text/html", contentType);
    }
}
