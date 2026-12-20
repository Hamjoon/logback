// -----------------------------------------------------------------------------
// Stub for the missing Logback‑Classic class.
// This file provides a minimal definition of the ILoggingEvent interface so that
// the HTMLLayoutBase test can compile without pulling in the full Logback‑Classic
// dependency.
// -----------------------------------------------------------------------------
package ch.qos.logback.classic.spi;

/**
 * Minimal stub of the {@code ch.qos.logback.classic.spi.ILoggingEvent}
 * interface required only for compilation of the test.  No methods are needed
 * for the purpose of exercising {@link HTMLLayoutBase#getFileFooter()}.
 */
public interface ILoggingEvent {
    // No members – the test never uses any functionality of the event.
}

// -----------------------------------------------------------------------------
// Fixed test class.
// -----------------------------------------------------------------------------
package ch.qos.logback.core.html;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Test for {@link HTMLLayoutBase#getFileFooter()}.
 */
public class HTMLLayoutBase_getFileFooter_13_STest {

    @Test
    public void testGetFileFooter() {
        // Create a minimal concrete instance of the abstract HTMLLayoutBase.
        HTMLLayoutBase layout = new HTMLLayoutBase() {
            @Override
            public String doLayout(ch.qos.logback.classic.spi.ILoggingEvent event) {
                // Not relevant for this test.
                return "";
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // Return an empty map – the footer does not depend on converters.
                return new HashMap<>();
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
