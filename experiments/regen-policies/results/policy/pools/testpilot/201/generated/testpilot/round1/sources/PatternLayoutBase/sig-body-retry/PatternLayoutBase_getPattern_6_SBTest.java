package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class PatternLayoutBase_getPattern_6_SBTest {

    @Test
    public void testGetPattern() {
        // Create a minimal concrete subclass of the abstract PatternLayoutBase
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public void start() {
                // No‑op for this test
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // Return an empty map – the test does not depend on any converters
                return new HashMap<>();
            }
        };

        // Before any pattern is set, getPattern() should return null
        assertNull("Pattern should be null before being set", layout.getPattern());

        // Define a sample pattern and set it
        String expectedPattern = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n";
        layout.setPattern(expectedPattern);

        // Verify that getPattern() returns the exact string that was set
        assertEquals("getPattern() should return the pattern that was set",
                     expectedPattern, layout.getPattern());
    }
}
