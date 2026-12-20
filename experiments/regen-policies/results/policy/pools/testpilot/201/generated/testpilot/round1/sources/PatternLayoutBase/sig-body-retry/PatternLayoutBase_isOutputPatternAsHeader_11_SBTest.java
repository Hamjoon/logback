package ch.qos.logback.core.pattern;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class PatternLayoutBase_isOutputPatternAsHeader_11_SBTest {

    @Test
    public void testIsOutputPatternAsHeader() {
        // Create a minimal concrete subclass of the abstract PatternLayoutBase
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // No actual formatting needed for this test
                return null;
            }

            @Override
            public Map<String, String> getDefaultConverterMap() {
                // Provide an empty converter map – sufficient for this test
                return new HashMap<>();
            }
        };

        // By default the flag should be false
        assertFalse("Default outputPatternAsHeader should be false", layout.isOutputPatternAsHeader());

        // Set the flag to true and verify the getter reflects the change
        layout.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting it", layout.isOutputPatternAsHeader());

        // Reset the flag to false and verify again
        layout.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after resetting it", layout.isOutputPatternAsHeader());
    }
}
