package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getFileFooter_13_SBDTest {

    @Test
    public void testGetFileFooter() {
        // HTMLLayoutBase is abstract, so we create an anonymous concrete subclass.
        HTMLLayoutBase<?> layout = new HTMLLayoutBase<Object>() {
            // No additional implementation needed for this test.
        };

        // Invoke the method under test.
        String footer = layout.getFileFooter();

        // Build the expected result using the same line separator constant
        // that the implementation uses.
        String expected = CoreConstants.LINE_SEPARATOR + "</body></html>";

        // Verify that the returned footer matches the expected string exactly.
        assertEquals("HTMLLayoutBase#getFileFooter should return a line separator followed by the HTML closing tags",
                     expected, footer);
    }
}
