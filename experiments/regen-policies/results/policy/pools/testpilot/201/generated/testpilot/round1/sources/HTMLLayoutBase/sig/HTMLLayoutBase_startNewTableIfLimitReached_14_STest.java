package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for the protected {@code startNewTableIfLimitReached} method of
 * {@link HTMLLayoutBase}.
 */
public class HTMLLayoutBase_startNewTableIfLimitReached_14_STest {

    /**
     * A concrete subclass that simply exposes the protected method so that it can be
     * invoked from the test.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {
        // expose the protected method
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
        layout.setMaxRowsPerTable(3);               // any positive limit
        setRowCount(layout, 1);                     // current rows < limit

        StringBuilder sbNotReached = new StringBuilder();
        layout.invokeStartNewTableIfLimitReached(sbNotReached);
        assertEquals("StringBuilder should be unchanged when limit not reached",
                0, sbNotReached.length());

        // --------------------------------------------------------------------
        // 2. When the row limit IS reached the method should close the current table
        //    and start a new one.  We verify that the expected HTML fragments appear.
        // --------------------------------------------------------------------
        layout.setMaxRowsPerTable(2);               // set a small limit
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

    /**
     * Helper that sets the protected {@code rowCount} field via reflection.
     */
    private static void setRowCount(HTMLLayoutBase<?> layout, int value) throws Exception {
        Field f = HTMLLayoutBase.class.getDeclaredField("rowCount");
        f.setAccessible(true);
        f.setInt(layout, value);
    }

    /**
     * Helper that reads a private/protected field via reflection.
     */
    private static Object getField(Object target, String name) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }
}
