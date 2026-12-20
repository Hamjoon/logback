package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class LayoutBase_getContentType_10_SBTest {

    @Test
    public void testGetContentType() {
        // LayoutBase is abstract; provide a minimal concrete implementation.
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not relevant for this test.
                return null;
            }
        };

        String contentType = layout.getContentType();

        // Verify the default content type.
        assertEquals("text/plain", contentType);
        // Also verify using a Hamcrest matcher.
        assertThat(contentType, Matchers.is("text/plain"));
    }
}
