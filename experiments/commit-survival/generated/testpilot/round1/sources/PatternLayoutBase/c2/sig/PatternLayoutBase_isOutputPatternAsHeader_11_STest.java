package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_isOutputPatternAsHeader_11_STest {

    @Test
    public void testIsOutputPatternAsHeader() {
        // Create a minimal concrete subclass of the abstract PatternLayoutBase
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null; // not relevant for this test
            }
        };

        // By default the flag should be false
        assertFalse("Default outputPatternAsHeader should be false", layout.isOutputPatternAsHeader());

        // After setting it to true, the getter must reflect the change
        layout.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting to true", layout.isOutputPatternAsHeader());

        // Setting it back to false must be reflected as well
        layout.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting to false", layout.isOutputPatternAsHeader());
    }
}
