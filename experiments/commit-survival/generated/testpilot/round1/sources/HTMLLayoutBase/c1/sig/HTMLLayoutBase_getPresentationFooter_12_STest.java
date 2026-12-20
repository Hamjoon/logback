package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getPresentationFooter_12_STest {

    @Test
    public void testGetPresentationFooter() {
        // HTMLLayoutBase is generic; we can use a raw type or an anonymous subclass.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {};

        // Build the expected footer string using the same line separator as the implementation.
        String expected = "</table>" + CoreConstants.LINE_SEPARATOR
                        + "</body>" + CoreConstants.LINE_SEPARATOR
                        + "</html>" + CoreConstants.LINE_SEPARATOR;

        String actual = layout.getPresentationFooter();

        // Verify that the footer matches the expected HTML structure.
        assertEquals("Presentation footer should match the expected HTML closing tags",
                     expected, actual);
    }
}
