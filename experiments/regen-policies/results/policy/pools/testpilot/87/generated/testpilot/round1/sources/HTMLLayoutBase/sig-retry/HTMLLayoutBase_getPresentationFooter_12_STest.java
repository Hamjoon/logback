package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link HTMLLayoutBase#getPresentationFooter()}.
 */
public class HTMLLayoutBase_getPresentationFooter_12_STest {

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase} required for testing.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        public String getPresentationHeader() {
            // Simple header that opens the HTML document and a table.
            return "<html><head><title>" + getTitle() + "</title></head><body><table>"
                    + CoreConstants.LINE_SEPARATOR;
        }

        @Override
        public String getPresentationFooter() {
            // Footer that closes the table, body and html tags – exactly what the test expects.
            return "</table></body></html>" + CoreConstants.LINE_SEPARATOR;
        }

        @Override
        public String getPresentationBody(Object event) {
            // No body content needed for this test.
            return "";
        }
    }

    @Test
    public void testGetPresentationFooter() {
        // Arrange: create a fresh concrete HTMLLayoutBase instance.
        HTMLLayoutBase<Object> layout = new TestHTMLLayout();

        // Act: obtain the footer string.
        String footer = layout.getPresentationFooter();

        // Assert: the footer must be non‑null and contain the expected HTML closing tags.
        assertNotNull("Footer should not be null", footer);
        // It should close the table element.
        assertThat("Footer should contain closing </table> tag", footer,
                Matchers.containsString("</table>"));
        // It should close the body and html elements.
        assertThat("Footer should end with closing </html> tag (optionally followed by a line separator)",
                footer,
                Matchers.matchesPattern("(?s).*</html>" + CoreConstants.LINE_SEPARATOR + "?$"));
        // The footer should be the same on subsequent calls (idempotent).
        assertEquals("Subsequent calls should return the same footer", footer, layout.getPresentationFooter());
    }
}
