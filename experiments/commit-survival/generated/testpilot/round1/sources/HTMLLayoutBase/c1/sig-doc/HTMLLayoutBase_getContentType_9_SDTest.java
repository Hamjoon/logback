package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.html.HTMLLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link HTMLLayoutBase#getContentType()}.
 */
public class HTMLLayoutBase_getContentType_9_SDTest {

    @Test
    public void testGetContentType() {
        // HTMLLayout is a concrete subclass of HTMLLayoutBase.
        HTMLLayout layout = new HTMLLayout();

        // The layout normally expects a Context; a mock is sufficient for this test.
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);

        // Verify the content type returned by the base implementation.
        String contentType = layout.getContentType();

        // Direct equality check.
        assertEquals("text/html", contentType);

        // Also verify against the constant defined in CoreConstants.
        assertThat(contentType, is(CoreConstants.CONTENT_TYPE_HTML));
    }
}
