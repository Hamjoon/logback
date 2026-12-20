package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class PatternLayoutBase_getPattern_6_SBTest {

    @Test
    public void testGetPattern() {
        // Create an anonymous concrete subclass of the abstract PatternLayoutBase
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test
                return null;
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // Provide a minimal (empty) converter map for the test
                return new HashMap<>();
            }
        };

        // Initially the pattern should be null
        assertNull("Pattern should be null before it is set", layout.getPattern());

        // Define a sample pattern and set it
        String expectedPattern = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n";
        layout.setPattern(expectedPattern);

        // Verify that getPattern returns the pattern that was set
        assertEquals("getPattern should return the pattern that was set", expectedPattern, layout.getPattern());
    }
}
