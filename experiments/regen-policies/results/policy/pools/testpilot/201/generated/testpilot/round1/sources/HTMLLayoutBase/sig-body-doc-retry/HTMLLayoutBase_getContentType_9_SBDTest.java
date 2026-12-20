package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test that the default content type provided by {@link HTMLLayoutBase}
 * is {@code "text/html"}.
 *
 * <p>The original test tried to use {@code HTMLLayout}, which is not
 * available in the compilation class‑path for this kata.  Instead we
 * instantiate an anonymous concrete subclass of {@code HTMLLayoutBase}
 * (which is the class that actually implements {@code getContentType()}).
 * The subclass only needs to implement the abstract {@code doLayout}
 * method; its body is irrelevant for this test.</p>
 */
public class HTMLLayoutBase_getContentType_9_SBDTest {

    @Test
    public void testGetContentType() {
        // Create a minimal concrete instance of HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // The layout of an event is not needed for this test
                return "";
            }
        };

        // Verify that the content type reported by the layout matches the expected value
        assertEquals("text/html", layout.getContentType());
    }
}
