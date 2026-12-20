package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getPresentationFooter_12_STest {

    @Test
    public void testGetPresentationFooter() {
        // Create a minimal concrete subclass of the abstract HTMLLayoutBase.
        // The abstract methods are implemented with harmless stubs because
        // they are not used by getPresentationFooter().
        HTMLLayoutBase layout = new HTMLLayoutBase() {
            @Override
            public String getHeader() {
                return "";
            }

            @Override
            public String getFooter() {
                return "";
            }
        };

        // Invoke the method under test
        String footer = layout.getPresentationFooter();

        // Build the expected footer string exactly as the implementation does
        String expected = "</table>" + CoreConstants.LINE_SEPARATOR
                        + "</body>" + CoreConstants.LINE_SEPARATOR
                        + "</html>" + CoreConstants.LINE_SEPARATOR;

        // Verify that the returned footer matches the expected value
        assertEquals("The presentation footer should match the expected HTML closing tags",
                     expected, footer);
    }
}
