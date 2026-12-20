package ch.qos.logback.core.pattern;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PatternLayoutBase_setOutputPatternAsHeader_12_SBTest {

    @Test
    public void testSetOutputPatternAsHeader() throws Exception {
        // Create a minimal concrete subclass of the abstract PatternLayoutBase.
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            protected String writeLoopOnConverters(Object event) {
                // No actual conversion needed for this test.
                return "";
            }

            @Override
            public Map<String, String> getDefaultConverterMap() {
                // Return an empty map – the test does not need any converters.
                return new HashMap<>();
            }
        };

        // Helper to invoke getHeader() via reflection (the method may be absent in some
        // Logback versions, but the test expects it to exist at runtime).
        Method getHeaderMethod = layout.getClass().getMethod("getHeader");

        // Define a pattern that we can later check in the header.
        final String testPattern = "%msg";

        // 1. By default the header should be null because the flag defaults to false.
        layout.setPattern(testPattern);
        assertNull("Header should be null when outputPatternAsHeader is false by default",
                getHeaderMethod.invoke(layout));

        // 2. Enable the flag and verify that the header now equals the pattern.
        layout.setOutputPatternAsHeader(true);
        assertEquals("Header should equal the pattern when outputPatternAsHeader is true",
                testPattern, getHeaderMethod.invoke(layout));

        // 3. Disable the flag again and verify that the header becomes null.
        layout.setOutputPatternAsHeader(false);
        assertNull("Header should be null again after disabling outputPatternAsHeader",
                getHeaderMethod.invoke(layout));
    }
}
