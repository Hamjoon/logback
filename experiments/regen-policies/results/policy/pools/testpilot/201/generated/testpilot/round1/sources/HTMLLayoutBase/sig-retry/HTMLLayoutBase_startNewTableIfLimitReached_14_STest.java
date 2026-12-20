package ch.qos.logback.core.html;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for the protected {@code startNewTableIfLimitReached} method of
 * {@link HTMLLayoutBase}.
 */
public class HTMLLayoutBase_startNewTableIfLimitReached_14_STest {

    /**
     * Concrete subclass that supplies the required abstract method and exposes the
     * protected {@code startNewTableIfLimitReached} method.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        /** Provide a minimal implementation for the abstract method. */
        @Override
        protected Map<String, Converter<Object>> getDefaultConverterSupplierMap() {
            // The layout does not need any converters for this test.
            return new HashMap<>();
        }

        /** Expose the protected method for testing. */
        void invokeStartNewTableIfLimitReached(StringBuilder sb) {
            super.startNewTableIfLimitReached(sb);
        }
    }

    @Test
    public void testStartNewTableIfLimitReached() throws Exception {
        // --------------------------------------------------------------------
        // 1. When the row limit has NOT been reached the StringBuilder must stay unchanged.
        // --------------------------------------------------------------------
        TestHTMLLayout layout = new TestHTMLLayout();
        setMaxRowsPerTable(layout, 3);               // any positive limit
        setRowCount(layout, 1);                       // current rows < limit

        StringBuilder sbNotReached = new StringBuilder();
        layout.invokeStartNewTableIfLimitReached(sbNotReached);
        assertEquals("StringBuilder should be unchanged when limit not reached",
                0, sbNotReached.length());

        // --------------------------------------------------------------------
        // 2. When the row limit IS reached the method should close the current table
        //    and start a new one.  We verify that the expected HTML fragments appear.
        // --------------------------------------------------------------------
        setMaxRowsPerTable(layout, 2);               // set a small limit
        setRowCount(layout, 2);                     // simulate that the limit has been hit

        StringBuilder sbReached = new StringBuilder();
        layout.invokeStartNewTableIfLimitReached(sbReached);

        // The method should have appended a closing </table> tag and a new <table> tag.
        String result = sbReached.toString();
        assertThat("Result should contain a closing table tag", result,
                Matchers.containsString("</table>"));
        assertThat("Result should contain an opening table tag", result,
                Matchers.containsString("<table"));

        // The method also resets the row count – we verify that via reflection.
        int rowCountAfter = (int) getField(layout, "rowCount");
        assertEquals("Row count must be reset to 0 after starting a new table",
                0, rowCountAfter);
    }

    /** Helper that sets the protected {@code rowCount} field via reflection. */
    private static void setRowCount(HTMLLayoutBase<?> layout, int value) throws Exception {
        Field f = HTMLLayoutBase.class.getDeclaredField("rowCount");
        f.setAccessible(true);
        f.setInt(layout, value);
    }

    /** Helper that sets the protected {@code maxRowsPerTable} field via reflection. */
    private static void setMaxRowsPerTable(HTMLLayoutBase<?> layout, int value) throws Exception {
        Field f = HTMLLayoutBase.class.getDeclaredField("maxRowsPerTable");
        f.setAccessible(true);
        f.setInt(layout, value);
    }

    /** Helper that reads a private/protected field via reflection. */
    private static Object getField(Object target, String name) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }
}
