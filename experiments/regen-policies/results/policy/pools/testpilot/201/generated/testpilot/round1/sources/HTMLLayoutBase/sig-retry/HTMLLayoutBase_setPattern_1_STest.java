package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ILoggingEvent;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Tests the {@link HTMLLayoutBase#setPattern(String)} method.
 * The test verifies that a pattern supplied via {@code setPattern}
 * is honoured when the layout formats a logging event.
 *
 * This version uses only the classes that are available in the
 * Logback *core* module (no dependency on logback‑classic).  A
 * minimal concrete subclass of {@link HTMLLayoutBase} is created
 * inline so that the abstract class can be instantiated.
 */
public class HTMLLayoutBase_setPattern_1_STest {

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase}.
     * All abstract methods return empty strings – the test only
     * cares about the pattern handling performed by the base class.
     */
    private static class MinimalHTMLLayout extends HTMLLayoutBase {
        @Override public String getContentType() { return "text/html"; }
        @Override public String getHeader() { return ""; }
        @Override public String getFooter() { return ""; }
        @Override public String getPresentationHeader() { return ""; }
        @Override public String getPresentationFooter() { return ""; }
    }

    @Test
    public void testSetPattern() {
        // Arrange: create a concrete HTMLLayout (subclass of HTMLLayoutBase)
        HTMLLayoutBase layout = new MinimalHTMLLayout();

        // Provide a mock Context – the layout only needs a non‑null context to start.
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);

        // Use a simple pattern that prints only the message.
        String pattern = "%msg";
        layout.setPattern(pattern);

        // Act: start the layout (this triggers parsing of the pattern)
        layout.start();
        assertTrue("Layout should be started", layout.isStarted());

        // Create a mock logging event with a known message.
        ILoggingEvent event = Mockito.mock(ILoggingEvent.class);
        Mockito.when(event.getMessage()).thenReturn("Hello‑World‑Message");

        // Obtain the formatted output.
        String result = layout.doLayout(event);

        // Assert: the result must contain the message and must not contain the raw pattern.
        assertNotNull("Resulting HTML must not be null", result);
        assertThat("Formatted output should contain the message",
                result, containsString("Hello‑World‑Message"));
        // The pattern itself should not appear literally in the output.
        assertThat("Pattern string should not appear verbatim",
                result, not(containsString(pattern)));
    }
}
