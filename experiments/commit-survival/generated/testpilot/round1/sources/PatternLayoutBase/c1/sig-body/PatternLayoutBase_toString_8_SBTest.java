package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_toString_8_SBTest {

    @Test
    public void testToString() {
        // Create a concrete instance of PatternLayoutBase (it is not abstract)
        PatternLayoutBase<Object> layout = new PatternLayoutBase<>();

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
