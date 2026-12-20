package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import java.util.Collections;
import java.util.Map;
import static org.junit.Assert.*;

public class PatternLayoutBase_setOutputPatternAsHeader_12_SBTest {

    @Test
    public void testSetOutputPatternAsHeader() {
        // Create a concrete instance of the abstract PatternLayoutBase
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Simple stub implementation – not used in this test
                return "";
            }

            @Override
            public Map<String, String> getDefaultConverterMap() {
                // No converters needed for this test
                return Collections.emptyMap();
            }
        };

        // Define a pattern that will be used as the header when the flag is true
        String testPattern = "%msg";
        layout.setPattern(testPattern);

        // By default the flag is false, so getHeader() must return null
        assertNull("Header should be null when outputPatternAsHeader is false by default",
                layout.getHeader());

        // Enable the flag – the header should now be the pattern string
        layout.setOutputPatternAsHeader(true);
        assertEquals("Header should equal the pattern when outputPatternAsHeader is true",
                testPattern, layout.getHeader());

        // Disable the flag again – header must revert to null
        layout.setOutputPatternAsHeader(false);
        assertNull("Header should be null again after disabling outputPatternAsHeader",
                layout.getHeader());
    }
}
