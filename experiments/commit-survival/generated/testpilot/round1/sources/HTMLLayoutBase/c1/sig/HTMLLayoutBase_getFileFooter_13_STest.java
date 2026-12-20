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
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class HTMLLayoutBase_getFileFooter_13_STest {

    @Test
    public void testGetFileFooter() {
        // HTMLLayoutBase is abstract, so we create an anonymous concrete subclass.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {};

        // Invoke the method under test.
        String footer = layout.getFileFooter();

        // Build the expected footer string according to the implementation contract.
        String expected = "</table>" + CoreConstants.LINE_SEPARATOR
                        + "</body>" + CoreConstants.LINE_SEPARATOR
                        + "</html>" + CoreConstants.LINE_SEPARATOR;

        // Verify the exact string.
        assertEquals("File footer should match the expected HTML closing tags with line separators",
                     expected, footer);

        // Additional sanity checks using Hamcrest matchers.
        assertThat("Footer must end with a line separator", footer, Matchers.endsWith(CoreConstants.LINE_SEPARATOR));
        assertThat("Footer must contain the closing </html> tag", footer, Matchers.containsString("</html>"));
    }
}
