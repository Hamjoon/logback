package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

/**
 * Test for {@link HTMLLayoutBase#getPresentationFooter()}.
 */
public class HTMLLayoutBase_getPresentationFooter_12_SBTest {

    /**
     * Minimal concrete subclass of {@link HTMLLayoutBase} that provides the
     * required abstract implementations.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        protected String getPresentationHeader() {
            return "";
        }

        @Override
        protected String getPresentationBodyPrefix() {
            return "";
        }

        @Override
        protected String getPresentationBodySuffix() {
            return "";
        }

        /**
         * {@link LayoutBase} (the superclass of {@link HTMLLayoutBase}) declares
         * {@code getDefaultConverterMap()} as abstract, so we must implement it
         * here. For the purpose of this test an empty map is sufficient.
         */
        @Override
        public Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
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
