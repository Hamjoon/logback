package ch.qos.logback.core.html;

import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;

import static org.junit.Assert.*;

public class HTMLLayoutBase_getTitle_8_STest {

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase} so that we can
     * instantiate it in the test. The {@code doLayout} method is not relevant for
     * the {@code getTitle}/{@code setTitle} behaviour, therefore it simply returns
     * an empty string.
     */
    private static class SimpleHTMLLayout extends HTMLLayoutBase<ILoggingEvent> {
        @Override
        public String doLayout(ILoggingEvent event) {
            return "";
        }
    }

    @Test
    public void testGetTitle() {
        // Use the concrete subclass defined above
        SimpleHTMLLayout layout = new SimpleHTMLLayout();

        // The default title defined in HTMLLayoutBase is "Logback"
        assertEquals("Default title should be 'Logback'", "Logback", layout.getTitle());

        // Change the title and verify the getter reflects the new value
        String newTitle = "My Custom Title";
        layout.setTitle(newTitle);
        assertEquals("Title should be updated to the new value", newTitle, layout.getTitle());
    }
}
