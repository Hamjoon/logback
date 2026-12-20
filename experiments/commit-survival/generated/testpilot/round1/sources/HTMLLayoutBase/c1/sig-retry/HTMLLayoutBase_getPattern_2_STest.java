package ch.qos.logback.core.html;

import ch.qos.logback.core.pattern.ConverterUtil;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getPattern_2_STest {

    @Test
    public void testGetPattern() {
        // Create a concrete instance of the abstract HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test.
                return null;
            }

            @Override
            public Map<String, String> getDefaultConverterMap() {
                // Provide the default converter map required by HTMLLayoutBase.
                return ConverterUtil.defaultConverterMap;
            }
        };

        // By default the pattern should be null (no pattern set yet).
        assertNull("Pattern should be null before it is set", layout.getPattern());

        // Define a pattern and set it on the layout.
        String expectedPattern = "%d{HH:mm:ss.SSS} %-5level %logger - %msg%n";
        layout.setPattern(expectedPattern);

        // Verify that getPattern returns the exact string that was set.
        assertEquals("getPattern should return the pattern that was set",
                     expectedPattern, layout.getPattern());
    }
}
