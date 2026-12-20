package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PatternLayoutBase_setOutputPatternAsHeader_12_STest {

    @Test
    public void testSetOutputPatternAsHeader() {
        // Create a concrete instance of the abstract PatternLayoutBase
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test
                return null;
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // Return an empty map – the concrete converters are not required for this test
                return new HashMap<>();
            }
        };

        // Provide a minimal Context required by the layout
        Context ctx = new ContextBase();
        layout.setContext(ctx);

        // Define a pattern that will be used as the header when the flag is true
        String testPattern = "myTestPattern-%msg";
        layout.setPattern(testPattern);

        // By default the header should be null (outputPatternAsHeader defaults to false)
        layout.start(); // start to initialise internal state
        assertNull("Header should be null when outputPatternAsHeader is false by default",
                layout.getHeader());
        layout.stop();

        // Enable outputPatternAsHeader and verify that the header equals the pattern
        layout.setOutputPatternAsHeader(true);
        layout.start();
        assertEquals("Header should match the pattern when outputPatternAsHeader is true",
                testPattern, layout.getHeader());
        layout.stop();

        // Disable outputPatternAsHeader again and verify that the header becomes null
        layout.setOutputPatternAsHeader(false);
        layout.start();
        assertNull("Header should be null after disabling outputPatternAsHeader",
                layout.getHeader());
        layout.stop();
    }
}
