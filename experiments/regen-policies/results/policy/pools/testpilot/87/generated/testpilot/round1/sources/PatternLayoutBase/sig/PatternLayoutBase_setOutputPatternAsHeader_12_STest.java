package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_setOutputPatternAsHeader_12_STest {

    @Test
    public void testSetOutputPatternAsHeader() {
        // Create a concrete instance of the abstract PatternLayoutBase
        PatternLayoutBase<String> layout = new PatternLayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Not relevant for this test
                return null;
            }
        };

        // Define a pattern that will be used as the header when the flag is true
        String pattern = "%msg";
        layout.setPattern(pattern);

        // When the flag is true, getHeader() should return the pattern
        layout.setOutputPatternAsHeader(true);
        assertEquals("Header should be the pattern when outputPatternAsHeader is true",
                pattern, layout.getHeader());

        // When the flag is false, getHeader() should return null
        layout.setOutputPatternAsHeader(false);
        assertNull("Header should be null when outputPatternAsHeader is false",
                layout.getHeader());
    }
}
