package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_toString_8_SBTest {

    @Test
    public void testToString() {
        // Create a minimal concrete subclass of the abstract PatternLayoutBase
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public void start() {
                // No‑op for the purpose of this test
            }
        };

        // 1. Verify toString when no pattern has been set (pattern == null)
        String expectedWhenNull = layout.getClass().getName() + "(\"null\")";
        assertEquals("toString() should reflect a null pattern", expectedWhenNull, layout.toString());

        // 2. Set a concrete pattern and verify toString reflects it
        String testPattern = "%msg%n";
        layout.setPattern(testPattern);
        // start() is not required for toString, but we invoke it to mimic normal usage
        layout.start();

        String expectedWithPattern = layout.getClass().getName() + "(\"" + testPattern + "\")";
        assertEquals("toString() should include the configured pattern", expectedWithPattern, layout.toString());
    }
}
