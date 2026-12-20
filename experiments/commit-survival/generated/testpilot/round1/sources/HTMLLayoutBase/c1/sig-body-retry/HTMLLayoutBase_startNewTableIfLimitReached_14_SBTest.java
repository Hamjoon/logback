package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class HTMLLayoutBase_startNewTableIfLimitReached_14_SBTest {

    @Test
    public void testStartNewTableIfLimitReached() {
        // Concrete subclass exposing the protected behaviour we want to test
        class TestLayout extends HTMLLayoutBase<Object> {
            @Override
            protected void buildHeaderRowForTable(StringBuilder sbuf) {
                // simple marker so we can verify the method was invoked
                sbuf.append("HEADER");
            }

            @Override
            public String doLayout(Object event) {
                // not needed for this test
                return null;
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // HTMLLayoutBase requires this abstract method; an empty map is sufficient for the test
                return Collections.emptyMap();
            }
        }

        TestLayout layout = new TestLayout();

        // -------------------------------------------------
        // 1. Counter below the limit → nothing should happen
        // -------------------------------------------------
        layout.counter = CoreConstants.TABLE_ROW_LIMIT - 1;
        StringBuilder sbBelow = new StringBuilder();
        layout.startNewTableIfLimitReached(sbBelow);

        // No content appended and counter unchanged
        assertEquals(0, sbBelow.length());
        assertEquals(CoreConstants.TABLE_ROW_LIMIT - 1, layout.counter);

        // -------------------------------------------------
        // 2. Counter at (or above) the limit → table reset
        // -------------------------------------------------
        layout.counter = CoreConstants.TABLE_ROW_LIMIT;
        StringBuilder sbAtLimit = new StringBuilder();
        layout.startNewTableIfLimitReached(sbAtLimit);

        // Expected output according to the implementation
        String expected = "</table>" + CoreConstants.LINE_SEPARATOR
                + "<p></p>"
                + "<table cellspacing=\"0\">" + CoreConstants.LINE_SEPARATOR
                + "HEADER";

        assertEquals(expected, sbAtLimit.toString());
        // Counter must be reset to zero
        assertEquals(0, layout.counter);
    }
}
