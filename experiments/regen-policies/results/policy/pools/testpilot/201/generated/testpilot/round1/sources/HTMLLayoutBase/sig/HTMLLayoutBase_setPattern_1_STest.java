package ch.qos.logback.core.html;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.LoggingEvent;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.html.HTMLLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link HTMLLayoutBase#setPattern(String)} method.
 * The test verifies that a pattern supplied via {@code setPattern}
 * is honoured when the layout formats a logging event.
 */
public class HTMLLayoutBase_setPattern_1_STest {

    @Test
    public void testSetPattern() {
        // Arrange: create a concrete HTMLLayout (subclass of HTMLLayoutBase)
        HTMLLayout layout = new HTMLLayout();

        // Provide a mock Context – the layout only needs a non‑null context to start.
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);

        // Use a simple pattern that prints only the message.
        String pattern = "%msg";
        layout.setPattern(pattern);

        // Act: start the layout (this triggers parsing of the pattern)
        layout.start();
        assertTrue("Layout should be started", layout.isStarted());

        // Create a logging event with a known message.
        Logger logger = new Logger("testLogger");
        LoggingEvent event = new LoggingEvent(
                "fqcn",               // fully qualified class name of the logger (irrelevant here)
                logger,
                Level.INFO,
                "Hello‑World‑Message",
                null,
                null);

        // Obtain the formatted output.
        String result = layout.doLayout(event);

        // Assert: the result must contain the message and must not contain the raw pattern.
        assertNotNull("Resulting HTML must not be null", result);
        assertThat("Formatted output should contain the message",
                result, org.hamcrest.Matchers.containsString("Hello‑World‑Message"));
        // The pattern itself should not appear literally in the output.
        assertThat("Pattern string should not appear verbatim",
                result, org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString(pattern)));
    }
}
