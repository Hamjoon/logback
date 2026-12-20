package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayoutBase;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link HTMLLayoutBase#getTitle()}.
 *
 * The original test tried to use {@code HTMLLayout}, which is not available in the
 * execution environment.  To keep the test self‑contained we create a minimal concrete
 * subclass of {@link HTMLLayoutBase} that implements the two abstract methods
 * {@code getPresentationHeader()} and {@code getPresentationFooter()}.  This allows us
 * to verify the default title and the behaviour of {@code setTitle}/{@code getTitle}
 * without depending on any external classes.
 */
public class HTMLLayoutBase_getTitle_8_SBDTest {

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase}.
     * It provides trivial HTML header/footer strings – the content is irrelevant for
     * the title tests.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<ILoggingEvent> {
        @Override
        public String getPresentationHeader() {
            return "<html><head><title>" + getTitle() + "</title></head><body>";
        }

        @Override
        public String getPresentationFooter() {
            return "</body></html>";
        }
    }

    @Test
    public void testGetTitle() {
        // Use the concrete TestHTMLLayout defined above
        TestHTMLLayout layout = new TestHTMLLayout();

        // Verify the default title defined in HTMLLayoutBase
        assertEquals("Logback", layout.getTitle());

        // Change the title and verify the getter reflects the new value
        String newTitle = "My Custom Title";
        layout.setTitle(newTitle);
        assertEquals(newTitle, layout.getTitle());
    }
}
