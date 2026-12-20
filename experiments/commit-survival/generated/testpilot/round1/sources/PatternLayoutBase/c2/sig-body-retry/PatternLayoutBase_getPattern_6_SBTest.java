package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

/**
 * Fixed test for {@link PatternLayoutBase#getPattern()}.
 * The anonymous subclass now implements the required abstract method
 * {@code getDefaultConverterMap()}.
 */
public class PatternLayoutBase_getPattern_6_SBTest {

    @Test
    public void testGetPattern() {
        // Create a concrete instance of the abstract PatternLayoutBase via an anonymous subclass
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test
                return null;
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // Return an empty, immutable map – sufficient for this test
                return Collections.emptyMap();
            }
        };

        // Verify the default pattern is null before any configuration
        assertNull("Pattern should be null before being set", layout.getPattern());

        // Set a pattern and verify that getPattern returns the exact value that was set
        String expectedPattern = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n";
        layout.setPattern(expectedPattern);
        assertEquals("getPattern should return the pattern that was set", expectedPattern, layout.getPattern());

        // Change the pattern to a different value and verify again
        String newPattern = "%msg%n";
        layout.setPattern(newPattern);
        assertEquals("getPattern should reflect the most recent pattern assignment", newPattern, layout.getPattern());
    }
}
