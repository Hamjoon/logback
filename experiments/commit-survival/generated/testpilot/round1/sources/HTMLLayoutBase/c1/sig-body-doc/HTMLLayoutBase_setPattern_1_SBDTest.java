package ch.qos.logback.core.html;

import ch.qos.logback.classic.spi.LoggingEvent;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class HTMLLayoutBase_setPattern_1_SBDTest {

    @Test
    public void testSetPattern() throws Exception {
        // Create a minimal concrete instance of the abstract HTMLLayoutBase
        HTMLLayoutBase<LoggingEvent> layout = new HTMLLayoutBase<LoggingEvent>() {
            @Override public String getHeader() { return ""; }
            @Override public String getFooter() { return ""; }
            @Override public String getContentType() { return "text/html"; }
            @Override public String doLayout(LoggingEvent event) { return ""; }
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
