package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link HTMLLayoutBase#getFileFooter()}.
 */
public class HTMLLayoutBase_getFileFooter_13_SDTest {

    @Test
    public void testGetFileFooter() {
        // HTMLLayoutBase is concrete in logback‑core, so we can instantiate it directly.
        HTMLLayoutBase layout = new HTMLLayoutBase();

        // Provide a (mocked) Context – the method under test does not depend on it,
        // but some LayoutBase implementations expect a non‑null context.
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);

        // The footer should be generated without needing to start the layout,
        // but calling start() mirrors normal usage and guarantees internal state init.
        layout.start();

        String footer = layout.getFileFooter();

        // Basic sanity checks
        assertNotNull("Footer must not be null", footer);
        assertFalse("Footer must not be empty", footer.isEmpty());

        // The footer must contain the expected closing HTML tags.
        assertThat(footer, Matchers.allOf(
                Matchers.containsString("</table>"),
                Matchers.containsString("</body>"),
                Matchers.containsString("</html>")
        ));

        // It should end with the platform‑independent line separator defined by Logback.
        assertTrue("Footer should end with Logback's line separator",
                footer.endsWith(CoreConstants.LINE_SEPARATOR));
    }
}
