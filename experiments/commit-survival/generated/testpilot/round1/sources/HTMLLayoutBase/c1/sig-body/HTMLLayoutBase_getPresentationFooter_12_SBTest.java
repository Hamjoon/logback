package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getPresentationFooter_12_SBTest {

    // Minimal concrete subclass of HTMLLayoutBase to allow instantiation.
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {
        @Override
        public String getPresentationHeader() {
            return "";
        }

        @Override
        public String getPresentationBodyPrefix() {
            return "";
        }

        @Override
        public String getPresentationBodySuffix() {
            return "";
        }
    }

    @Test
    public void testGetPresentationFooter() {
        TestHTMLLayout layout = new TestHTMLLayout();
        String footer = layout.getPresentationFooter();

        // Verify that the footer is exactly the expected HTML closing tag.
        assertNotNull("Footer should not be null", footer);
        assertEquals("Footer should close the table element", "</table>", footer);
        // Additional sanity check: length should be 8 characters.
        assertEquals(8, footer.length());
    }
}
