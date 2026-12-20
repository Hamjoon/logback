package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link HTMLLayoutBase#getFileFooter()}.
 */
public class HTMLLayoutBase_getFileFooter_13_STest {

    @Test
    public void testGetFileFooter() {
        // Create a minimal concrete instance of the abstract HTMLLayoutBase.
        HTMLLayoutBase layout = new HTMLLayoutBase() {
            @Override
            public String doLayout(ILoggingEvent event) {
                // Not relevant for this test.
                return "";
            }
        };

        // The footer should never be null.
        String footer = layout.getFileFooter();
        assertNotNull("Footer must not be null", footer);

        // It should contain the expected closing HTML tags.
        assertTrue("Footer should contain closing </table> tag", footer.contains("</table>"));
        assertTrue("Footer should contain closing </body> tag", footer.contains("</body>"));
        assertTrue("Footer should contain closing </html> tag", footer.contains("</html>"));

        // The footer should be consistent across multiple invocations.
        String footerAgain = layout.getFileFooter();
        assertEquals("Footer should be identical on subsequent calls", footer, footerAgain);
    }
}
