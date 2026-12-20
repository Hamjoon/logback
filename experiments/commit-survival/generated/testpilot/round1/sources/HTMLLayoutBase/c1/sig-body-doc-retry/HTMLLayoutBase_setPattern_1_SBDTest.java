package ch.qos.logback.core.html;

import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class HTMLLayoutBase_setPattern_1_SBDTest {

    @Test
    public void testSetPattern() throws Exception {
        // Create a minimal concrete instance of the abstract HTMLLayoutBase
        HTMLLayoutBase<ILoggingEvent> layout = new HTMLLayoutBase<ILoggingEvent>() {
            @Override
            public String getHeader() {
                return "";
            }

            @Override
            public String getFooter() {
                return "";
            }

            @Override
            public String getContentType() {
                return "text/html";
            }

            @Override
            public String doLayout(ILoggingEvent event) {
                return "";
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // The base class expects a non‑null map; an empty map is sufficient for this test.
                return Collections.emptyMap();
            }
        };

        // Verify the initial state of the pattern field (should be null)
        Field patternField = HTMLLayoutBase.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        assertNull("Pattern should be null before setPattern()", patternField.get(layout));

        // Set a new pattern
        String testPattern = "%msg%n%level";
        layout.setPattern(testPattern);

        // Verify that the internal 'pattern' field now holds the supplied value
        Object actualPattern = patternField.get(layout);
        assertEquals("Pattern field should be updated by setPattern()", testPattern, actualPattern);
    }
}
