package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import java.util.Collections;
import java.util.Map;
import static org.junit.Assert.*;

public class PatternLayoutBase_setPattern_7_SBTest {

    @Test
    public void testSetPattern() {
        // Create a minimal concrete subclass of the abstract PatternLayoutBase
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test
                return null;
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // Return an empty map – the test does not depend on any converters
                return Collections.emptyMap();
            }
        };

        // Verify that a non‑null pattern is stored correctly
        String pattern = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n";
        layout.setPattern(pattern);
        assertEquals("Pattern should be set correctly", pattern, layout.getPattern());

        // Verify that setting a null pattern results in a null value
        layout.setPattern(null);
        assertNull("Pattern should be null after setting null", layout.getPattern());
    }
}
