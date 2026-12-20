package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@link HTMLLayoutBase#start()} method using the concrete {@link HTMLLayout}
 * implementation.
 */
public class HTMLLayoutBase_start_5_STest {

    @Test
    public void testStart() {
        // Use the concrete subclass – HTMLLayout – because HTMLLayoutBase is abstract.
        HTMLLayout layout = new HTMLLayout();

        // Provide a (mocked) Context – start() expects a non‑null context
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);

        // Before start the layout must not be started and the pattern is null
        assertFalse(layout.isStarted());
        assertNull(layout.getPattern());

        // Invoke the method under test
        layout.start();

        // After start the layout must be marked as started
        assertTrue(layout.isStarted());

        // The pattern should have been initialised to the default pattern
        assertNotNull(layout.getPattern());
        // The default pattern contains the %date conversion word
        assertThat(layout.getPattern(), Matchers.containsString("%date"));

        // The header generated for HTML output must be non‑null and contain HTML tags
        String header = layout.getHeader();
        assertNotNull(header);
        assertThat(header, Matchers.containsString("<html"));
        assertThat(header, Matchers.containsString("<head"));
        assertThat(header, Matchers.containsString("<body"));
    }
}
