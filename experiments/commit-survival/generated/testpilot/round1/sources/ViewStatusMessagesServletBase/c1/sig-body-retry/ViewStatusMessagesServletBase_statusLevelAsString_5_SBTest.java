package ch.qos.logback.core.status;

import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Tests the {@code statusLevelAsString(Status)} method of
 * {@link ViewStatusMessagesServletBase}.
 */
public class ViewStatusMessagesServletBase_statusLevelAsString_5_SBTest {

    /**
     * Simple concrete subclass that exposes the protected {@code statusLevelAsString}
     * method for testing.
     */
    private static class TestServlet extends ViewStatusMessagesServletBase {
        // Implement the abstract method required by ViewStatusMessagesServletBase.
        @Override
        public String getPageTitle(HttpServletRequest request, HttpServletResponse response) {
            // The title is irrelevant for this test, so we simply return null.
            return null;
        }

        // Helper method to call the protected method under test.
        public String invoke(Status s) {
            return statusLevelAsString(s);
        }
    }

    @Test
    public void testStatusLevelAsString() {
        TestServlet servlet = new TestServlet();

        // INFO level should return plain "INFO"
        Status info = Mockito.mock(Status.class);
        Mockito.when(info.getEffectiveLevel()).thenReturn(Status.INFO);
        assertEquals("INFO", servlet.invoke(info));

        // WARN level should be wrapped in a span with class "warn"
        Status warn = Mockito.mock(Status.class);
        Mockito.when(warn.getEffectiveLevel()).thenReturn(Status.WARN);
        assertEquals("<span class=\"warn\">WARN</span>", servlet.invoke(warn));

        // ERROR level should be wrapped in a span with class "error"
        Status error = Mockito.mock(Status.class);
        Mockito.when(error.getEffectiveLevel()).thenReturn(Status.ERROR);
        assertEquals("<span class=\"error\">ERROR</span>", servlet.invoke(error));

        // An unknown level should result in null
        Status unknown = Mockito.mock(Status.class);
        Mockito.when(unknown.getEffectiveLevel()).thenReturn(-1);
        assertNull(servlet.invoke(unknown));
    }
}
