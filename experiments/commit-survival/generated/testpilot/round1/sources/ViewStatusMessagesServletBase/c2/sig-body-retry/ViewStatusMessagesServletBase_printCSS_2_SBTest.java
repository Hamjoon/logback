package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.PrintWriter;
import java.io.StringWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Tests the {@code printCSS(String, PrintWriter)} method of
 * {@link ViewStatusMessagesServletBase}.
 */
public class ViewStatusMessagesServletBase_printCSS_2_SBTest {

    @Test
    public void testPrintCSS() throws Exception {
        // Mock the abstract dependency required by ViewStatusMessagesServletBase
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);

        // Create a minimal concrete instance of the abstract class
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            @Override
            protected StatusManager getStatusManager() {
                return mockStatusManager;
            }

            // The abstract base class also requires a page‑title implementation.
            @Override
            protected String getPageTitle(HttpServletRequest request,
                                          HttpServletResponse response) {
                return "Test Page";
            }
        };

        // Capture the output written by printCSS
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        servlet.printCSS("anyRef", printWriter);
        printWriter.flush();

        String css = stringWriter.toString();

        // Basic structural checks
        assertTrue("CSS should start with the opening STYLE tag",
                css.startsWith("  <STYLE TYPE=\"text/css\">\r\n"));
        assertTrue("CSS should end with the closing STYLE tag",
                css.endsWith("  </STYLE>\r\n"));

        // Verify that key CSS rules are present
        assertThat(css, Matchers.containsString(".warn  { font-weight: bold; color: #FF6600;}"));
        assertThat(css, Matchers.containsString(".error { font-weight: bold; color: #CC0000;}"));
        assertThat(css, Matchers.containsString("table { margin-left: 2em; margin-right: 2em; border-left: 2px solid #AAA; }"));
        assertThat(css, Matchers.containsString("tr.even { background: #FFFFFF; }"));
        assertThat(css, Matchers.containsString("tr.odd  { background: #EAEAEA; }"));
        assertThat(css, Matchers.containsString("td { padding-right: 1ex; padding-left: 1ex; border-right: 2px solid #AAA; }"));
        assertThat(css, Matchers.containsString("td.date { text-align: right; font-family: courier, monospace; font-size: smaller; }"));
        assertThat(css, Matchers.containsString("td.level { text-align: right; }"));
        assertThat(css, Matchers.containsString("tr.header { background: #596ED5; color: #FFF; font-weight: bold; font-size: larger; }"));
        assertThat(css, Matchers.containsString("td.exception { background: #A2AEE8; white-space: pre; font-family: courier, monospace;}"));

        // Ensure the line separators used are the ones defined by CoreConstants
        String expectedLineSep = CoreConstants.LINE_SEPARATOR;
        // The method mixes a hard‑coded "\r\n" with CoreConstants.LINE_SEPARATOR.
        // Verify that at least one occurrence of the CoreConstants line separator is present.
        assertTrue("Output should contain CoreConstants.LINE_SEPARATOR",
                css.contains(expectedLineSep));
    }
}
