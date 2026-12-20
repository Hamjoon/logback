package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

public class PatternLayoutBase_toString_8_SBTest {

    @Test
    public void testToString() {
        // Create a minimal concrete subclass of the abstract PatternLayoutBase
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public void start() {
                // No‑op for the purpose of this test
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // The test does not need any converters, so return an empty map
                return Collections.emptyMap();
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
