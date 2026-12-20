package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getFileFooter_13_STest {

    @Test
    public void testGetFileFooter() {
        // HTMLLayoutBase is abstract, so we create an anonymous concrete subclass.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test.
                return null;
            }

            @Override
            public Map<String, Supplier<?>> getDefaultConverterSupplierMap() {
                // Minimal implementation – the test does not depend on converters.
                return Collections.emptyMap();
            }
        };

        // Invoke the method under test.
        String footer = layout.getFileFooter();

        // Basic sanity checks.
        assertNotNull("Footer must not be null", footer);
        assertFalse("Footer must not be empty", footer.isEmpty());

        // Build the expected footer string according to the implementation contract.
        String expected = "</table>" + CoreConstants.LINE_SEPARATOR
                        + "</body>" + CoreConstants.LINE_SEPARATOR
                        + "</html>" + CoreConstants.LINE_SEPARATOR;

        // Verify the exact content.
        assertEquals("Footer does not match the expected HTML closing tags", expected, footer);

        // Additional structural checks (optional but reinforces correctness).
        assertTrue("Footer should end with a line separator", footer.endsWith(CoreConstants.LINE_SEPARATOR));
        assertTrue("Footer should contain closing </table> tag", footer.contains("</table>"));
        assertTrue("Footer should contain closing </body> tag", footer.contains("</body>"));
        assertTrue("Footer should contain closing </html> tag", footer.contains("</html>"));
    }
}
