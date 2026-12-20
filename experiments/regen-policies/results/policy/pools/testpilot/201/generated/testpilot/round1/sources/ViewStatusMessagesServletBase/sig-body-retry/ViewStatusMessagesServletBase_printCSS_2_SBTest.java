package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link ViewStatusMessagesServletBase#printCSS(String, java.io.PrintWriter)}.
 */
public class ViewStatusMessagesServletBase_printCSS_2_SBTest {

    @Test
    public void testPrintCSS() {
        // Arrange: create a concrete instance of the abstract base class
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            // Minimal implementation of the abstract method(s) required for instantiation
            @Override
            public String getPageTitle(HttpServletRequest request, HttpServletResponse response) {
                return "";
            }
        };

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);

        // Act: invoke the method under test
        servlet.printCSS("unusedLocalRef", pw);
        pw.flush(); // ensure all data is written to the StringWriter

        // Build the expected CSS output exactly as the implementation does
        String expected = ""
                + "  <STYLE TYPE=\"text/css\">\r\n"
                + "    .warn  { font-weight: bold; color: #FF6600;} \r\n"
                + "    .error { font-weight: bold; color: #CC0000;} \r\n"
                + "    table { margin-left: 2em; margin-right: 2em; border-left: 2px solid #AAA; }\r\n"
                + "    tr.even { background: #FFFFFF; }\r\n"
                + "    tr.odd  { background: #EAEAEA; }\r\n"
                + "    td { padding-right: 1ex; padding-left: 1ex; border-right: 2px solid #AAA; }\r\n"
                + "    td.date { text-align: right; font-family: courier, monospace; font-size: smaller; }"
                + CoreConstants.LINE_SEPARATOR
                + "  td.level { text-align: right; }"
                + CoreConstants.LINE_SEPARATOR
                + "    tr.header { background: #596ED5; color: #FFF; font-weight: bold; font-size: larger; }"
                + CoreConstants.LINE_SEPARATOR
                + "  td.exception { background: #A2AEE8; white-space: pre; font-family: courier, monospace;}"
                + CoreConstants.LINE_SEPARATOR
                + "  </STYLE>\r\n";

        // Assert: the generated CSS matches the expected string
        assertEquals("CSS output should match the expected format", expected, sw.toString());
    }
}
