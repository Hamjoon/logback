package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_isOutputPatternAsHeader_11_STest {

    @Test
    public void testIsOutputPatternAsHeader() {
        // Use an anonymous concrete implementation of PatternLayoutBase
        PatternLayoutBase<String> layout = new PatternLayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Simple pass‑through implementation – the actual layout logic is irrelevant for this test
                return event;
            }
        };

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
