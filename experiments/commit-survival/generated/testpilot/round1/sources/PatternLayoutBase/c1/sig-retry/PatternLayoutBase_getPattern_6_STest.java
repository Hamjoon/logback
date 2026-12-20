package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

public class PatternLayoutBase_getPattern_6_STest {

    @Test
    public void testGetPattern() {
        // Create a concrete instance of the abstract PatternLayoutBase using an anonymous subclass.
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public void start() {
                // No‑op for this test; we only need the object to exist.
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // Return an empty, immutable map – sufficient for this test.
                return Collections.emptyMap();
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
