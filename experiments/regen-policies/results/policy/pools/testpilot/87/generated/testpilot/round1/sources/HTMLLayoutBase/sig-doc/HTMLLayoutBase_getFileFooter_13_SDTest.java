package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getFileFooter_13_SDTest {

    @Test
    public void testGetFileFooter() {
        // HTMLLayoutBase is generic; we can use a raw type or an anonymous subclass.
        HTMLLayoutBase<?> layout = new HTMLLayoutBase<Object>() {
            // No additional behaviour required for this test.
        };

        String footer = layout.getFileFooter();

        // Build the expected footer string according to the implementation in Logback.
        String expected = "</table>" + CoreConstants.LINE_SEPARATOR
                        + "</body>" + CoreConstants.LINE_SEPARATOR
                        + "</html>" + CoreConstants.LINE_SEPARATOR;

        // Verify that the returned footer matches the expected value exactly.
        assertEquals("HTMLLayoutBase#getFileFooter() should return the correct HTML footer",
                     expected, footer);
    }
}
