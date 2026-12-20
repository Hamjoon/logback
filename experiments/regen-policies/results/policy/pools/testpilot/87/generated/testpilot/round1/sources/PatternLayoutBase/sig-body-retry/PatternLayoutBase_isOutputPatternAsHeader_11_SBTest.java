package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

/**
 * Test for the {@code outputPatternAsHeader} flag in {@link PatternLayoutBase}.
 */
public class PatternLayoutBase_isOutputPatternAsHeader_11_SBTest {

    @Test
    public void testIsOutputPatternAsHeader() {
        // Create an anonymous concrete subclass of the abstract PatternLayoutBase
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test
                return null;
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // Minimal implementation – the test does not depend on the map contents
                return new HashMap<>();
            }
        };

        // By default the flag should be false
        assertFalse("Default outputPatternAsHeader should be false",
                layout.isOutputPatternAsHeader());

        // Set the flag to true and verify the getter reflects the change
        layout.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting to true",
                layout.isOutputPatternAsHeader());

        // Reset the flag to false and verify again
        layout.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting to false",
                layout.isOutputPatternAsHeader());
    }
}
