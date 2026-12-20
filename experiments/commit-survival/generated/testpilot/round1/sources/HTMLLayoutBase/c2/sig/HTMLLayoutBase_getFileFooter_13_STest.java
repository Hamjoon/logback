package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getFileFooter_13_STest {

    @Test
    public void testGetFileFooter() {
        // HTMLLayoutBase is not abstract, but it is generic in the original source.
        // Creating an anonymous subclass avoids any generic‑type issues.
        HTMLLayoutBase layout = new HTMLLayoutBase() {};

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
