package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getFileFooter_13_SBTest {

    @Test
    public void testGetFileFooter() {
        // Arrange: create a concrete HTMLLayout (subclass of HTMLLayoutBase)
        HTMLLayout layout = new HTMLLayout();

        // Act: invoke the method under test
        String footer = layout.getFileFooter();

        // Assert: the footer should consist of a line separator followed by the closing tags
        String expected = System.getProperty("line.separator") + "</body></html>";
        assertEquals("HTMLLayoutBase#getFileFooter() should return the correct footer string",
                     expected, footer);
    }
}
