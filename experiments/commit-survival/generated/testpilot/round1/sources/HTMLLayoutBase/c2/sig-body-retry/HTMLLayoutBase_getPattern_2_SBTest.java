package ch.qos.logback.core.html;

import ch.qos.logback.core.LayoutBase;
import java.util.Collections;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getPattern_2_SBTest {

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
            protected Map<String, String> getDefaultConverterMap() {
                // Return an empty map – the concrete implementation is irrelevant for this test
                return Collections.emptyMap();
            }
        };

        // By default the pattern should be null
        assertNull("Pattern should be null before it is set", layout.getPattern());

        // Set a specific pattern and verify that getPattern returns it unchanged
        String expectedPattern = "%d{HH:mm:ss.SSS} %-5level %logger - %msg%n";
        layout.setPattern(expectedPattern);
        assertEquals("Pattern returned by getPattern() does not match the one set",
                     expectedPattern, layout.getPattern());
    }
}
