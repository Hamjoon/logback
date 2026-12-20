package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

/**
 * Test for {@link HTMLLayoutBase#startNewTableIfLimitReached(StringBuilder)}.
 */
public class HTMLLayoutBase_startNewTableIfLimitReached_14_STest {

    /**
     * Concrete subclass exposing the protected fields and method for testing.
     */
    private static class TestLayout extends HTMLLayoutBase<Object> {

        // expose rowCount for assertions
        int getRowCount() {
            return this.rowCount;
        }

        // helpers to initialise the protected fields
        void setRowCount(int rowCount) {
            this.rowCount = rowCount;
        }

        void setMaxRowsPerTable(int maxRowsPerTable) {
            this.maxRowsPerTable = maxRowsPerTable;
        }

        // dummy implementation required by HTMLLayoutBase
        @Override
        public String doLayout(Object event) {
            return "";
        }

        // HTMLLayoutBase declares this abstract; we provide a minimal implementation.
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }
    }

    @Test
    public void testStartNewTableIfLimitReached() {
        // Arrange: create layout with a small maxRowsPerTable limit
        TestLayout layout = new TestLayout();
        layout.setMaxRowsPerTable(2);   // after 2 rows a new table should start
        layout.setRowCount(0);          // start counting from zero
        StringBuilder sb = new StringBuilder();

        // Act & Assert: first call – no table break yet
        layout.startNewTableIfLimitReached(sb);
        assertEquals("No HTML should be emitted on first call", "", sb.toString());
        assertEquals("Row count should be 1 after first call", 1, layout.getRowCount());

        // Act & Assert: second call – still no break
        layout.startNewTableIfLimitReached(sb);
        assertEquals("No HTML should be emitted on second call", "", sb.toString());
        assertEquals("Row count should be 2 after second call", 2, layout.getRowCount());

        // Act: third call – limit exceeded, a new table should be started
        layout.startNewTableIfLimitReached(sb);

        // Assert: the StringBuilder now contains the closing and opening table tags
        String result = sb.toString();
        assertTrue("Result should contain closing table tag", result.contains("</table>"));
        assertTrue("Result should contain opening table tag", result.contains("<table"));
        // The exact opening tag used by HTMLLayoutBase (including attributes) is verified loosely
        assertTrue("Opening tag should contain class=\"logback\"", result.contains("class=\"logback\""));

        // Assert: rowCount is reset to 1 (the first row of the new table)
        assertEquals("Row count should be reset to 1 after starting a new table", 1, layout.getRowCount());
    }
}
