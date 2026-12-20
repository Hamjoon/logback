package ch.qos.logback.core.html;

import ch.qos.logback.core.LayoutBase;
import java.util.Collections;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getFileFooter_13_SBDTest {

    @Test
    public void testGetFileFooter() {
        // Create a minimal concrete instance of HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test
                return "";
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // HTMLLayoutBase requires this abstract method; an empty map is sufficient for the test
                return Collections.emptyMap();
            }
        };

        // Expected footer: line separator followed by the closing HTML tags
        String expected = System.lineSeparator() + "</body></html>";

        // Invoke the method under test
        String footer = layout.getFileFooter();

        // Verify that the footer matches the expected value
        assertEquals("HTMLLayoutBase#getFileFooter should return the correct footer",
                expected, footer);

        // Verify that repeated calls return the same result (idempotent)
        assertEquals("Repeated calls should return the same footer",
                expected, layout.getFileFooter());
    }
}
