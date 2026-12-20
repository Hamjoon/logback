package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import java.util.Collections;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getPattern_2_SBDTest {

    @Test
    public void testGetPattern() {
        // Create a minimal concrete instance of the abstract HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test
                return null;
            }

            @Override
            public Map<String, String> getDefaultConverterMap() {
                // Provide an empty converter map for the test instance
                return Collections.emptyMap();
            }
        };

        // By default the pattern should be the core default conversion pattern ("%msg%n")
        assertEquals(CoreConstants.DEFAULT_CONVERSION_PATTERN, layout.getPattern());

        // Change the pattern and verify that the getter reflects the new value
        String newPattern = "%d{HH:mm:ss.SSS} %-5level %logger - %msg%n";
        layout.setPattern(newPattern);
        assertEquals(newPattern, layout.getPattern());
    }
}
