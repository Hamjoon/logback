package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getFileFooter_13_SBTest {

    @Test
    public void testGetFileFooter() {
        // Arrange: create a concrete subclass of HTMLLayoutBase (the original HTMLLayout class is not present)
        HTMLLayoutBase layout = new HTMLLayoutBase() {
            @Override
            public String doLayout(ILoggingEvent event) {
                // Minimal implementation – not used in this test
                return "";
            }
        };
        // a Context is not required for getFileFooter, but setting one mirrors normal usage
        Context ctx = new ContextBase();
        layout.setContext(ctx);

        // Act: invoke the method under test
        String footer = layout.getFileFooter();

        // Assert: the footer must start with the line separator and end with the expected HTML tags
        String expected = CoreConstants.LINE_SEPARATOR + "</body></html>";
        assertEquals("Footer string does not match the expected value", expected, footer);
        // Additional sanity checks
        assertTrue("Footer should start with a line separator", footer.startsWith(CoreConstants.LINE_SEPARATOR));
        assertTrue("Footer should end with </body></html>", footer.endsWith("</body></html>"));
    }
}
