package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_isOutputPatternAsHeader_11_STest {

    @Test
    public void testIsOutputPatternAsHeader() {
        // Use a concrete implementation of PatternLayoutBase
        PatternLayout<String> layout = new PatternLayout<>();

        // By default the flag should be false
        assertFalse("Default outputPatternAsHeader should be false", layout.isOutputPatternAsHeader());

        // Enable the flag and verify
        layout.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting to true", layout.isOutputPatternAsHeader());

        // Disable the flag again and verify
        layout.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting to false", layout.isOutputPatternAsHeader());
    }
}
