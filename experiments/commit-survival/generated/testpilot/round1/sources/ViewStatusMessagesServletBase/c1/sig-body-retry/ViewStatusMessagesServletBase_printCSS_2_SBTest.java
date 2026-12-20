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
            @Override
            protected String getPageTitle(HttpServletRequest request, HttpServletResponse response) {
                // Minimal implementation for the test – title is not used here
                return "";
            }

            @Override
            protected String getPageHeader(HttpServletRequest request, HttpServletResponse response) {
                // Minimal implementation for the test – header is not used here
                return "";
            }
        };

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);

        // Act: invoke the method under test
        servlet.printCSS("unusedLocalRef", pw);
        pw.flush(); // ensure all data is written to the StringWriter

        // Build the expected CSS output exactly as the implementation does
        String ls = CoreConstants.LINE_SEPARATOR; // the constant used inside the method
        StringBuilder expected = new StringBuilder();
        expected.append("  <STYLE TYPE=\"text/css\">").append(ls);
        expected.append("    .warn  { font-weight: bold; color: #FF6600;} ").append(ls);
        expected.append("    .error { font-weight: bold; color: #CC0000;} ").append(ls);
        expected.append("    table { margin-left: 2em; margin-right: 2em; border-left: 2px solid #AAA; }").append(ls);
        expected.append("    tr.even { background: #FFFFFF; }").append(ls);
        expected.append("    tr.odd  { background: #EAEAEA; }").append(ls);
        expected.append("    td { padding-right: 1ex; padding-left: 1ex; border-right: 2px solid #AAA; }").append(ls);
        expected.append("    td.date { text-align: right; font-family: courier, monospace; font-size: smaller; }").append(ls);
        expected.append("    td.level { text-align: right; }").append(ls);
        expected.append("    tr.header { background: #596ED5; color: #FFF; font-weight: bold; font-size: larger; }").append(ls);
        expected.append("    td.exception { background: #A2AEE8; white-space: pre; font-family: courier, monospace;}").append(ls);
        expected.append("  </STYLE>").append(ls);

        // Assert: the produced CSS matches the expected string
        assertEquals("CSS output should match the hard‑coded template", expected.toString(), sw.toString());
    }
}
