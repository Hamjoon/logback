package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getFileFooter_13_SBDTest {

    @Test
    public void testGetFileFooter() {
        // HTMLLayoutBase is a concrete class (generic), we can instantiate it directly.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>();

        // The method under test should return a line separator followed by the HTML closing tags.
        String expected = System.getProperty("line.separator") + "</body></html>";
        String actual = layout.getFileFooter();

        // Verify the exact string returned.
        assertEquals("File footer does not match the expected value.", expected, actual);

        // Additional sanity checks (optional but useful):
        // 1. It must start with the platform line separator.
        assertTrue("Footer should start with a line separator.", actual.startsWith(System.getProperty("line.separator")));

        // 2. It must end with the closing HTML tags.
        assertTrue("Footer should end with </body></html>", actual.endsWith("</body></html>"));
    }
}
