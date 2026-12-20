package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertNotNull;

/**
 * Tests for {@link HTMLLayoutBase#getFileFooter()}.
 */
public class HTMLLayoutBase_getFileFooter_13_SDTest {

    @Test
    public void testGetFileFooter() {
        // Create a minimal concrete subclass of the (abstract) HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String getPattern() {
                // a trivial pattern – the actual value is irrelevant for the footer.
                return "%msg";
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // No custom converters needed for this test.
                return Collections.emptyMap();
            }
        };

        // Provide a mock Context (required by LayoutBase.start()) and start the layout.
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);
        layout.start();

        // Invoke the method under test.
        String footer = layout.getFileFooter();

        // Basic sanity checks.
        assertNotNull("Footer must not be null", footer);
        // The footer should contain the closing HTML tags that Logback's HTML layout emits.
        assertThat("Footer should contain closing </html> tag", footer, containsString("</html>"));
        assertThat("Footer should contain closing </body> tag", footer, containsString("</body>"));
        assertThat("Footer should contain closing </table> tag", footer, containsString("</table>"));
        // It should end with a line separator (as defined by CoreConstants).
        assertThat("Footer should end with the standard line separator",
                footer, endsWith(CoreConstants.LINE_SEPARATOR));
    }
}
