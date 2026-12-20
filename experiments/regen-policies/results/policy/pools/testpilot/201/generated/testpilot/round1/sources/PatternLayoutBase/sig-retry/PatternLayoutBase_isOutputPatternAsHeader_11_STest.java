package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class PatternLayoutBase_isOutputPatternAsHeader_11_STest {

    @Test
    public void testIsOutputPatternAsHeader() {
        // Create a minimal concrete subclass of the abstract PatternLayoutBase
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            protected Converter<Object> buildConverter(String conversionWord) {
                // For this test we never need a real converter, so return null.
                return null;
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // Return an empty map – the actual contents are irrelevant for this test.
                return new HashMap<>();
            }
        };

        // By default the flag should be false
        assertFalse("Default outputPatternAsHeader should be false", layout.isOutputPatternAsHeader());

        // Set the flag to true and verify
        layout.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting to true", layout.isOutputPatternAsHeader());

        // Set the flag back to false and verify again
        layout.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting to false", layout.isOutputPatternAsHeader());
    }
}
