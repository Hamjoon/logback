package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link PatternLayoutBase#getPattern()}.
 */
public class PatternLayoutBase_getPattern_6_STest {

    @Test
    public void testGetPattern() {
        // Create a minimal concrete subclass of the abstract PatternLayoutBase
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test
                return null;
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // Provide an empty converter map – sufficient for this test
                return new HashMap<>();
            }
        };

        // Initially the pattern should be null
        assertNull("Pattern should be null before it is set", layout.getPattern());

        // Set a pattern and verify that getPattern returns the same value
        String expectedPattern = "%msg %n";
        layout.setPattern(expectedPattern);
        assertEquals("getPattern should return the pattern that was set", expectedPattern, layout.getPattern());

        // Provide a mock Context and start the layout to ensure normal lifecycle does not alter the pattern
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);
        layout.start();

        // After start, the pattern must remain unchanged
        assertEquals("Pattern must remain unchanged after start()", expectedPattern, layout.getPattern());

        // Verify that the layout reports being started
        assertTrue("Layout should be started after calling start()", layout.isStarted());
    }
}
