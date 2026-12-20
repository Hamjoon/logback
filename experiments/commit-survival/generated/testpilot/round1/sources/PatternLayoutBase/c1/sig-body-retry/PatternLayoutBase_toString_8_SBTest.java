package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

public class PatternLayoutBase_toString_8_SBTest {

    @Test
    public void testToString() {
        // Create a concrete instance of PatternLayoutBase via an anonymous subclass
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public Map<String, String> getEffectiveConverterMap() {
                // For this test we don't need any converters, so return an empty map
                return Collections.emptyMap();
            }
        };

        // 1. Verify default pattern (null) representation
        String expectedDefault = "ch.qos.logback.core.pattern.PatternLayoutBase(\"null\")";
        assertEquals("toString() should reflect a null pattern", expectedDefault, layout.toString());

        // 2. Set a custom pattern and verify the string representation
        String customPattern = "%d{HH:mm:ss.SSS} %-5level %logger - %msg%n";
        layout.setPattern(customPattern);
        String expectedCustom = "ch.qos.logback.core.pattern.PatternLayoutBase(\"" + customPattern + "\")";
        assertEquals("toString() should include the configured pattern", expectedCustom, layout.toString());
    }
}
