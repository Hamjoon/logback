package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * Test for {@link ViewStatusMessagesServletBase#printCSS(String, java.io.PrintWriter)}.
 */
public class ViewStatusMessagesServletBase_printCSS_2_SBTest {

    @Test
    public void testPrintCSS() {
        // Arrange: create a concrete instance of the abstract base class
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            // No additional behaviour needed for the test
        };

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);

        // Act: invoke the method under test
        servlet.printCSS("unusedLocalRef", pw);
        pw.flush(); // ensure all data is written to the StringWriter

        // Build the expected CSS output exactly as the implementation does
        String ls = CoreConstants.LINE_SEPARATOR; // the constant used inside the method
        StringBuilder expected = new StringBuilder();
        expected.append("  <STYLE TYPE=\"text/css\">\r\n");
        expected.append("    .warn  { font-weight: bold; color: #FF6600;} \r\n");
        expected.append("    .error { font-weight: bold; color: #CC0000;} \r\n");
        expected.append("    table { margin-left: 2em; margin-right: 2em; border-left: 2px solid #AAA; }\r\n");
        expected.append("    tr.even { background: #FFFFFF; }\r\n");
        expected.append("    tr.odd  { background: #EAEAEA; }\r\n");
        expected.append("    td { padding-right: 1ex; padding-left: 1ex; border-right: 2px solid #AAA; }\r\n");
        expected.append("    td.date { text-align: right; font-family: courier, monospace; font-size: smaller; }");
        expected.append(ls);
        expected.append("  td.level { text-align: right; }");
        expected.append(ls);
        expected.append("    tr.header { background: #596ED5; color: #FFF; font-weight: bold; font-size: larger; }");
        expected.append(ls);
        expected.append("  td.exception { background: #A2AEE8; white-space: pre; font-family: courier, monospace;}");
        expected.append(ls);
        expected.append("  </STYLE>\r\n");

        // Assert: the produced CSS matches the expected string
        assertEquals("CSS output should match the hard‑coded template", expected.toString(), sw.toString());
    }
}
