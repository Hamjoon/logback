package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getFileFooter_13_SBTest {

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase}.
     * The abstract methods are overridden with simple stubs because
     * they are not relevant for testing {@code getFileFooter()}.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase {
        @Override
        public String getPresentationHeader() {
            return "";
        }

        @Override
        public String getPresentationFooter() {
            return "";
        }

        @Override
        public String getHeader() {
            return "";
        }

        @Override
        public String getFooter() {
            return "";
        }
    }

    @Test
    public void testGetFileFooter() {
        // Arrange: create a concrete HTMLLayoutBase (via the test subclass)
        HTMLLayoutBase layout = new TestHTMLLayout();

        // Act: invoke the method under test
        String footer = layout.getFileFooter();

        // Assert: the footer should consist of a line separator followed by the closing tags
        String expected = System.getProperty("line.separator") + "</body></html>";
        assertEquals("HTMLLayoutBase#getFileFooter() should return the correct footer string",
                     expected, footer);
    }
}
