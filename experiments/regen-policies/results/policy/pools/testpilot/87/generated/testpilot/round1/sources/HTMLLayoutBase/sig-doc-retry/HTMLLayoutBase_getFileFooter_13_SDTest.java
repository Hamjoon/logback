package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class HTMLLayoutBase_getFileFooter_13_SDTest {

    @Test
    public void testGetFileFooter() {
        // HTMLLayoutBase is abstract; provide a minimal concrete implementation.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // The footer does not depend on converters, so an empty map is sufficient.
                return Collections.emptyMap();
            }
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
