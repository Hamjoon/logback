package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class PatternLayoutBase_setOutputPatternAsHeader_12_SBTest {

    @Test
    public void testSetOutputPatternAsHeader() throws Exception {
        // Create a minimal concrete subclass of the abstract PatternLayoutBase
        PatternLayoutBase<String> layout = new PatternLayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                return event;
            }
        };

        // Access the private field that stores the flag via reflection
        Field flagField = PatternLayoutBase.class.getDeclaredField("outputPatternAsHeader");
        flagField.setAccessible(true);

        // Verify the default value (should be false)
        assertFalse("Default outputPatternAsHeader should be false", (Boolean) flagField.get(layout));

        // Set the flag to true and verify
        layout.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting true", (Boolean) flagField.get(layout));

        // Set the flag back to false and verify
        layout.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting false", (Boolean) flagField.get(layout));
    }
}
