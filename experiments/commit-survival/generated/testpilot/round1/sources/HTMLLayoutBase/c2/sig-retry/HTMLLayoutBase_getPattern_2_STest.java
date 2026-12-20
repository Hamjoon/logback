package ch.qos.logback.core.html;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.html.HTMLLayoutBase;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getPattern_2_STest {

    @Test
    public void testGetPattern() {
        // Create a concrete instance of HTMLLayoutBase via an anonymous subclass
        HTMLLayoutBase layout = new HTMLLayoutBase() {
            @Override
            public String doLayout(ILoggingEvent event) {
                // Minimal implementation – not needed for pattern testing
                return "";
            }
        };

        // Verify that the default pattern is non‑null (HTMLLayoutBase supplies a default)
        String defaultPattern = layout.getPattern();
        assertNotNull("Default pattern should not be null", defaultPattern);

        // Set a custom pattern and ensure the getter returns exactly what was set
        String customPattern = "%d{HH:mm:ss.SSS} %-5level %logger - %msg%n";
        layout.setPattern(customPattern);
        assertEquals("Getter should return the pattern set via setter",
                     customPattern, layout.getPattern());
    }
}
