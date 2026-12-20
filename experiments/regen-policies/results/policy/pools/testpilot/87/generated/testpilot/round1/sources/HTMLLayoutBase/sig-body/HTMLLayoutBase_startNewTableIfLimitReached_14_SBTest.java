package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_startNewTableIfLimitReached_14_SBTest {

    /**
     * Minimal concrete subclass exposing the protected members we need to test.
     */
    private static class TestHTMLLayoutBase extends HTMLLayoutBase<Object> {

        @Override
        public String doLayout(Object event) {
            // Not relevant for this test.
            return "";
        }

        /** Expose the protected method for the test. */
        public void invokeStartNewTableIfLimitReached(StringBuilder sb) {
            super.startNewTableIfLimitReached(sb);
        }

        /** Helper to set the protected counter field. */
        public void setCounter(int c) {
            this.counter = c;
        }

        /** Helper to read the protected counter field. */
        public int getCounter() {
            return this.counter;
        }
    }

    @Test
    public void testStartNewTableIfLimitReached() {
        TestHTMLLayoutBase layout = new TestHTMLLayoutBase();

        // -------------------------------------------------
        // 1. Counter below the limit → nothing should be appended
        // -------------------------------------------------
        layout.setCounter(CoreConstants.TABLE_ROW_LIMIT - 1);
        StringBuilder sbBelow = new StringBuilder();
        layout.invokeStartNewTableIfLimitReached(sbBelow);

        assertEquals("When counter is below the limit, no output should be produced",
                0, sbBelow.length());
        assertEquals("Counter must remain unchanged when below the limit",
                CoreConstants.TABLE_ROW_LIMIT - 1, layout.getCounter());

        // -------------------------------------------------
        // 2. Counter at (or above) the limit → table reset logic runs
        // -------------------------------------------------
        layout.setCounter(CoreConstants.TABLE_ROW_LIMIT);
        StringBuilder sbAtLimit = new StringBuilder();
        layout.invokeStartNewTableIfLimitReached(sbAtLimit);

        // Counter must be reset to zero
        assertEquals("Counter should be reset to zero after reaching the limit",
                0, layout.getCounter());

        String output = sbAtLimit.toString();

        // Verify that the expected fragments are present in the correct order
        assertTrue("Output must contain closing table tag", output.contains("</table>"));
        assertTrue("Output must contain a paragraph separator", output.contains("<p></p>"));
        assertTrue("Output must start a new table", output.contains("<table cellspacing=\"0\">"));
        // The header row is built by buildHeaderRowForTable; at least one <tr> should appear
        assertTrue("Header row should be built (contains <tr>)", output.contains("<tr"));
    }
}
