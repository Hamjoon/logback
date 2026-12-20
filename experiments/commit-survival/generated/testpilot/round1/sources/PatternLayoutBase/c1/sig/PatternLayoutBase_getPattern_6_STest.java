package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_getPattern_6_STest {

    @Test
    public void testGetPattern() {
        // Create a concrete instance of the abstract PatternLayoutBase using an anonymous subclass.
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public void start() {
                // No-op for this test; we only need the object to exist.
            }
        };

        // 1. Verify the default pattern is null before any configuration.
        assertNull("Pattern should be null before it is set", layout.getPattern());

        // 2. Set a specific pattern and verify that getPattern returns the exact value.
        String expectedPattern = "%msg%n";
        layout.setPattern(expectedPattern);
        assertEquals("Pattern should match the value set via setPattern()", expectedPattern, layout.getPattern());
    }
}
