package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getFileFooter_13_SBTest {

    @Test
    public void testGetFileFooter() {
        // Arrange: create an anonymous concrete subclass of HTMLLayoutBase
        HTMLLayoutBase layout = new HTMLLayoutBase() {
            // No additional behaviour needed for this test
        };

        // Act: obtain the file footer string
        String footer = layout.getFileFooter();

        // Assert: it must start with the platform line separator and end with the expected HTML tags
        String expected = System.getProperty("line.separator") + "</body></html>";
        assertEquals("File footer does not match the expected value", expected, footer);
        // Additional sanity checks
        assertTrue("Footer should start with a line separator", footer.startsWith(System.getProperty("line.separator")));
        assertTrue("Footer should end with </body></html>", footer.endsWith("</body></html>"));
    }
}
