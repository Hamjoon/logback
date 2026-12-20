package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_toString_8_STest {

    // Concrete subclass needed because PatternLayoutBase is abstract.
    private static class TestPatternLayout extends PatternLayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // No actual layout logic required for this test.
            return null;
        }
    }

    @Test
    public void testToString() {
        TestPatternLayout layout = new TestPatternLayout();

        // Test with a non‑null pattern.
        layout.setPattern("%msg");
        String expected = "TestPatternLayout(%msg)";
        assertEquals("toString() should include class name and pattern", expected, layout.toString());

        // Test with a null pattern – the implementation should handle null gracefully.
        layout.setPattern(null);
        expected = "TestPatternLayout(null)";
        assertEquals("toString() should represent a null pattern as the string \"null\"", expected, layout.toString());
    }
}
