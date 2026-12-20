package ch.qos.logback.core.pattern;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_toString_8_SBTest {

    @Test
    public void testToString() {
        // Create a minimal concrete subclass of the abstract PatternLayoutBase
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test
                return null;
            }
        };

        // 1. Verify toString when no pattern has been set (pattern == null)
        String expectedWhenNull = layout.getClass().getName() + "(\"null\")";
        assertEquals("toString() should reflect a null pattern", expectedWhenNull, layout.toString());

        // 2. Set a concrete pattern and verify the string representation
        String pattern = "%msg %n";
        layout.setPattern(pattern);
        String expectedWithPattern = layout.getClass().getName() + "(\"" + pattern + "\")";
        assertEquals("toString() should include the configured pattern", expectedWithPattern, layout.toString());
    }
}
