package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class HTMLLayoutBase_getFileFooter_13_STest {

    @Test
    public void testGetFileFooter() {
        // Provide a concrete implementation of the abstract HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            protected Map<String, Converter<Object>> getDefaultConverterMap() {
                // For the purpose of this test an empty map is sufficient
                return new HashMap<>();
            }
        };

        // The method under test
        String footer = layout.getFileFooter();

        // Basic sanity checks
        assertNotNull("Footer must not be null", footer);
        assertTrue("Footer should contain closing </table> tag", footer.contains("</table>"));
        assertTrue("Footer should contain closing </body> tag", footer.contains("</body>"));
        assertTrue("Footer should contain closing </html> tag", footer.contains("</html>"));

        // The default implementation appends a line separator at the end
        assertTrue("Footer should end with the platform line separator",
                footer.endsWith(CoreConstants.LINE_SEPARATOR));

        // Re‑invoking the method must yield an equal string (idempotent)
        assertEquals("Repeated calls must return the same footer", footer, layout.getFileFooter());
    }
}
