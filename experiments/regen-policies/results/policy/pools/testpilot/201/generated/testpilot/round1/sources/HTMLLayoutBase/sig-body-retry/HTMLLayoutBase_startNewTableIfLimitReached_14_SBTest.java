package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class HTMLLayoutBase_startNewTableIfLimitReached_14_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code startNewTableIfLimitReached}
     * method and overrides {@code buildHeaderRowForTable} so we can verify its effect.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        // we don't need the full start‑up logic for this test
        public void start() {
            // no‑op
        }

        @Override
        public String getContentType() {
            return "text/html";
        }

        // expose the protected method via a public wrapper
        public void invokeStartNewTableIfLimitReached(StringBuilder sb) throws Exception {
            Method m = HTMLLayoutBase.class.getDeclaredMethod(
                    "startNewTableIfLimitReached", StringBuilder.class);
            m.setAccessible(true);
            m.invoke(this, sb);
        }

        // replace the real header generation with a deterministic marker
        @Override
        protected void buildHeaderRowForTable(StringBuilder sbuf) {
            sbuf.append("<tr><th>TEST-HEADER</th></tr>");
            sbuf.append(CoreConstants.LINE_SEPARATOR);
        }

        // required abstract method from HTMLLayoutBase
        @Override
        protected Map<String, Supplier<Converter<Object>>> getDefaultConverterSupplierMap() {
            return Collections.emptyMap();
        }
    }

    @Test
    public void testStartNewTableIfLimitReached() throws Exception {
        TestHTMLLayout layout = new TestHTMLLayout();
        StringBuilder sb = new StringBuilder();

        // -----------------------------------------------------------------
        // 1. Counter below the limit – method should do nothing.
        // -----------------------------------------------------------------
        setCounter(layout, 0);
        layout.invokeStartNewTableIfLimitReached(sb);
        assertEquals("When counter < limit, StringBuilder must stay empty", 0, sb.length());
        assertEquals("Counter must stay unchanged when below limit", 0, getCounter(layout));

        // -----------------------------------------------------------------
        // 2. Counter exactly at the limit – method should reset counter and
        //    append the expected HTML fragments.
        // -----------------------------------------------------------------
        setCounter(layout, CoreConstants.TABLE_ROW_LIMIT);
        layout.invokeStartNewTableIfLimitReached(sb);

        // counter must be reset to 0
        assertEquals("Counter must be reset to 0 after reaching the limit",
                0, getCounter(layout));

        // Expected fragments
        String lineSep = CoreConstants.LINE_SEPARATOR;
        String expected = "</table>" + lineSep
                + "<p></p>"
                + "<table cellspacing=\"0\">" + lineSep
                + "<tr><th>TEST-HEADER</th></tr>" + lineSep;

        assertEquals("StringBuilder content does not match expected output",
                expected, sb.toString());
    }

    // -----------------------------------------------------------------
    // Helper reflection utilities
    // -----------------------------------------------------------------
    private static void setCounter(HTMLLayoutBase<?> layout, int value) throws Exception {
        Field counterField = HTMLLayoutBase.class.getDeclaredField("counter");
        counterField.setAccessible(true);
        counterField.setInt(layout, value);
    }

    private static int getCounter(HTMLLayoutBase<?> layout) throws Exception {
        Field counterField = HTMLLayoutBase.class.getDeclaredField("counter");
        counterField.setAccessible(true);
        return counterField.getInt(layout);
    }
}
