package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link HTMLLayoutBase#startNewTableIfLimitReached(StringBuilder)}.
 */
public class HTMLLayoutBase_startNewTableIfLimitReached_14_STest {

    @Test
    public void testStartNewTableIfLimitReached() throws Exception {
        // Create a minimal concrete subclass of HTMLLayoutBase (the class is abstract).
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null;
            }

            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }

            // HTMLLayoutBase declares this abstract method; we provide a simple implementation.
            @Override
            public Map<String, Converter<Object>> getDefaultConverterMap() {
                return new HashMap<>();
            }
        };

        // Use reflection to set the protected fields maxRowsPerTable and rowCount.
        Field maxRowsField = HTMLLayoutBase.class.getDeclaredField("maxRowsPerTable");
        maxRowsField.setAccessible(true);
        Field rowCountField = HTMLLayoutBase.class.getDeclaredField("rowCount");
        rowCountField.setAccessible(true);

        // -----------------------------------------------------------------
        // Scenario 1 – the limit is reached and a new table must be started.
        // -----------------------------------------------------------------
        maxRowsField.setInt(layout, 2);   // limit = 2 rows per table
        rowCountField.setInt(layout, 2); // current count already at the limit

        StringBuilder sb = new StringBuilder();
        layout.startNewTableIfLimitReached(sb);

        // The method should have appended a closing </table> and a new opening <table>.
        assertThat(sb.toString(), containsString("</table>"));
        assertThat(sb.toString(), containsString("<table"));
        // After starting a new table the internal row counter must be reset to 1.
        assertEquals(1, rowCountField.getInt(layout));

        // -----------------------------------------------------------------
        // Scenario 2 – the limit is NOT reached; nothing should be appended.
        // -----------------------------------------------------------------
        sb.setLength(0);                     // clear the buffer
        rowCountField.setInt(layout, 0);     // reset counter to 0 (no rows yet)

        layout.startNewTableIfLimitReached(sb);

        // No HTML fragments should have been added.
        assertEquals("", sb.toString());
        // The row counter should have been incremented to 1.
        assertEquals(1, rowCountField.getInt(layout));
    }
}
