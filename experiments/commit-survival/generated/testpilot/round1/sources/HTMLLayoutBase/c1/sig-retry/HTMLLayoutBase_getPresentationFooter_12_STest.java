package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getPresentationFooter_12_STest {

    @Test
    public void testGetPresentationFooter() {
        // Create a concrete instance of the abstract HTMLLayoutBase by providing
        // an implementation for the required abstract method getDefaultConverterMap().
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public Map<String, String> getDefaultConverterMap() {
                // For the purpose of this test the default converter map can be empty.
                return new HashMap<>();
            }
        };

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
