package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

/**
 * Test for {@link HTMLLayoutBase#startNewTableIfLimitReached(StringBuilder)}.
 */
public class HTMLLayoutBase_startNewTableIfLimitReached_14_STest {

    /**
     * Minimal concrete subclass so we can instantiate {@link HTMLLayoutBase}.
     * Only the abstract methods are implemented with trivial behaviour.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        public String doLayout(Object event) {
            // Not needed for this test
            return null;
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // The real implementation returns a map of default converters.
            // For this test an empty map is sufficient.
            return Collections.emptyMap();
        }
    }

    @Test
    public void testStartNewTableIfLimitReached() throws Exception {
        // Arrange: layout with a small maxRows limit
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setMaxRows(2);               // after 2 rows a new table must be started
        StringBuilder sb = new StringBuilder();

        // Act: invoke the method three times – the third call should trigger a new table
        layout.startNewTableIfLimitReached(sb); // rowCount = 1
        layout.startNewTableIfLimitReached(sb); // rowCount = 2

        // No table delimiters should have been added yet
        String afterTwoCalls = sb.toString();
        assertFalse("No closing table tag expected before limit is reached",
                afterTwoCalls.contains("</table>"));
        assertFalse("No opening table tag expected before limit is reached",
                afterTwoCalls.contains("<table"));

        // Third call – limit exceeded, a new table must be started
        layout.startNewTableIfLimitReached(sb);
        String afterThreeCalls = sb.toString();

        // Assert: the buffer now contains the expected HTML fragments
        assertTrue("Closing table tag should be added when limit is reached",
                afterThreeCalls.contains("</table>"));
        assertTrue("Opening table tag should be added when limit is reached",
                afterThreeCalls.contains("<table"));

        // Exactly one occurrence of each fragment should be present
        assertEquals("Exactly one closing table tag expected",
                1, countOccurrences(afterThreeCalls, "</table>"));
        assertEquals("Exactly one opening table tag expected",
                1, countOccurrences(afterThreeCalls, "<table"));

        // Verify that the internal row counter has been reset to 1
        Field rowCountField = HTMLLayoutBase.class.getDeclaredField("rowCount");
        rowCountField.setAccessible(true);
        int rowCount = (int) rowCountField.get(layout);
        assertEquals("Row count should be reset after starting a new table", 1, rowCount);
    }

    // Helper to count non‑overlapping occurrences of a substring
    private static int countOccurrences(String source, String sub) {
        int count = 0;
        int idx = 0;
        while ((idx = source.indexOf(sub, idx)) != -1) {
            count++;
            idx += sub.length();
        }
        return count;
    }
}
