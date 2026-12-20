package ch.qos.logback.core.html;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_setPattern_1_SBTest {

    // Concrete subclass exposing the protected 'pattern' field for verification
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // Not needed for this test
            return null;
        }

        String getPattern() {
            return this.pattern;
        }
    }

    @Test
    public void testSetPattern() {
        TestHTMLLayout layout = new TestHTMLLayout();

        // Verify that a non‑null pattern is stored correctly
        String pattern = "%msg%newline";
        layout.setPattern(pattern);
        assertEquals("Pattern should be stored exactly as supplied", pattern, layout.getPattern());

        // Verify that setting a null pattern results in a null field
        layout.setPattern(null);
        assertNull("Pattern should be null after setting null", layout.getPattern());
    }
}
