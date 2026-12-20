package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_setOutputPatternAsHeader_12_STest {

    // Minimal concrete subclass of PatternLayoutBase to allow instantiation.
    private static class SimplePatternLayout extends PatternLayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // No actual formatting needed for this test.
            return "";
        }
    }

    @Test
    public void testSetOutputPatternAsHeader() {
        SimplePatternLayout layout = new SimplePatternLayout();

        // Set a pattern that will be used as the header when the flag is true.
        String testPattern = "my-test-pattern-%msg";
        layout.setPattern(testPattern);
        layout.start(); // compile the pattern (required before header is usable)

        // By default the header should be null because the flag is false.
        assertNull("Header should be null when outputPatternAsHeader is false by default",
                layout.getHeader());

        // Enable the flag – the header should now be the pattern string.
        layout.setOutputPatternAsHeader(true);
        assertEquals("Header should equal the pattern when outputPatternAsHeader is true",
                testPattern, layout.getHeader());

        // Disable the flag again – the header should revert to null.
        layout.setOutputPatternAsHeader(false);
        assertNull("Header should be null again after disabling outputPatternAsHeader",
                layout.getHeader());
    }
}
