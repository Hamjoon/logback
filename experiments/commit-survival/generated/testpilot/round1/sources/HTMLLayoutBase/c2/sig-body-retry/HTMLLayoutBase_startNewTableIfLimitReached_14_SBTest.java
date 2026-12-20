package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

/**
 * Test for {@link HTMLLayoutBase#startNewTableIfLimitReached(StringBuilder)}.
 */
public class HTMLLayoutBase_startNewTableIfLimitReached_14_SBTest {

    /**
     * Concrete subclass of {@link HTMLLayoutBase} that exposes the protected
     * {@code startNewTableIfLimitReached} method and provides a deterministic
     * implementation of {@code buildHeaderRowForTable}.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        /** Expose the protected method for the test */
        public void invokeStartNewTableIfLimitReached(StringBuilder sbuf) {
            startNewTableIfLimitReached(sbuf);
        }

        /** Simple header row so we can verify that the method was invoked */
        protected void buildHeaderRowForTable(StringBuilder sbuf) {
            sbuf.append("HEADER");
        }

        /** Required abstract methods – not used in this test */
        @Override
        public String getPresentationHeader() {
            return "";
        }

        @Override
        public String getPresentationFooter() {
            return "";
        }

        /** Required abstract method from {@link LayoutBase} */
        @Override
        public Map<String, String> getDefaultConverterMap() {
            return new HashMap<>();
        }
    }

    @Test
    public void testStartNewTableIfLimitReached() {
        // Arrange: create layout, set counter to the limit, and prepare a StringBuilder
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.counter = CoreConstants.TABLE_ROW_LIMIT; // simulate reaching the limit
        StringBuilder sb = new StringBuilder();

        // Act: invoke the method under test
        layout.invokeStartNewTableIfLimitReached(sb);

        // Assert: the counter should be reset
        assertEquals("Counter must be reset to 0 after table reset", 0, layout.counter);

        // Assert: the StringBuilder must contain the expected fragments
        String result = sb.toString();
        assertTrue("Result must contain closing table tag", result.contains("</table>"));
        assertTrue("Result must contain a paragraph separator", result.contains("<p></p>"));
        assertTrue("Result must contain opening table tag with correct attribute",
                result.contains("<table cellspacing=\"0\">"));
        assertTrue("Result must contain the header row added by buildHeaderRowForTable",
                result.contains("HEADER"));
    }
}
