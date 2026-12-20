package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getPattern_2_SBDTest {

    @Test
    public void testGetPattern() {
        // Create a minimal concrete instance of HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String getContentType() {
                // HTMLLayoutBase requires a concrete content type.
                return "text/html";
            }
        };

        // Verify that the default pattern is non‑null (the class supplies a default).
        assertNotNull("Default pattern should not be null", layout.getPattern());

        // Set a custom conversion pattern and verify that getPattern returns it.
        String customPattern = "%d{HH:mm:ss} %-5level %logger - %msg%n";
        layout.setPattern(customPattern);
        assertEquals("The pattern returned by getPattern() should match the one set via setPattern()", 
                     customPattern, layout.getPattern());
    }
}
