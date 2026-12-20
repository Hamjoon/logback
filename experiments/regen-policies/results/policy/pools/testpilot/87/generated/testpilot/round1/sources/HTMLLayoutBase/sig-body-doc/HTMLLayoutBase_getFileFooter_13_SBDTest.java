package ch.qos.logback.core.html;

import ch.qos.logback.core.LayoutBase;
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
        };

        // Expected footer: line separator followed by the closing HTML tags
        String expected = System.getProperty("line.separator") + "</body></html>";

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
