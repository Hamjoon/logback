// File: ch/qos/logback/core/status/ViewStatusMessagesServletBase_printHeader_4_STest.java
package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link ViewStatusMessagesServletBase#printHeader(StringBuilder)}.
 */
public class ViewStatusMessagesServletBase_printHeader_4_STest {

    @Test
    public void testPrintHeader() {
        // Create a minimal concrete subclass of the abstract servlet.
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            @Override
            protected String getPageTitle(javax.servlet.http.HttpServletRequest req,
                                          javax.servlet.http.HttpServletResponse resp) {
                // Simple title sufficient for the test.
                return "Test Title";
            }

            @Override
            protected StatusManager getStatusManager() {
                // Header generation does not depend on the status manager,
                // so returning null is sufficient for the test.
                return null;
            }
        };

        StringBuilder buf = new StringBuilder();
        servlet.printHeader(buf);
        String output = buf.toString();

        // Basic sanity checks – the header should contain the expected HTML fragments.
        assertThat(output, Matchers.containsString("<html>"));
        assertThat(output, Matchers.containsString("</head>"));
        assertThat(output, Matchers.containsString("<body>"));

        // The method should terminate each line with the Logback line separator.
        assertTrue("Header should end with a line separator",
                output.endsWith(CoreConstants.LINE_SEPARATOR));
    }
}
