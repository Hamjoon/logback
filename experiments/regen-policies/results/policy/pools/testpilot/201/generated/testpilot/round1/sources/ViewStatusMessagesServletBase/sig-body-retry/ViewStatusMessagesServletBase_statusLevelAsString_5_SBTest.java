package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.Transform;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Tests for {@link ViewStatusMessagesServletBase#statusLevelAsString(Status)}.
 */
public class ViewStatusMessagesServletBase_statusLevelAsString_5_SBTest {

    @Test
    public void testStatusLevelAsString() {
        // Create a minimal concrete instance of the abstract servlet.
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            @Override
            protected StatusManager getStatusManager() {
                // Not needed for this test.
                return null;
            }

            @Override
            protected String getPageTitle(HttpServletRequest request, HttpServletResponse response) {
                // Not needed for this test.
                return null;
            }
        };

        // INFO level should be rendered as plain text.
        Status info = Mockito.mock(Status.class);
        Mockito.when(info.getEffectiveLevel()).thenReturn(Status.INFO);
        assertEquals("INFO", servlet.statusLevelAsString(info));

        // WARN level should be wrapped in a span with class "warn".
        Status warn = Mockito.mock(Status.class);
        Mockito.when(warn.getEffectiveLevel()).thenReturn(Status.WARN);
        assertEquals("<span class=\"warn\">WARN</span>", servlet.statusLevelAsString(warn));

        // ERROR level should be wrapped in a span with class "error".
        Status error = Mockito.mock(Status.class);
        Mockito.when(error.getEffectiveLevel()).thenReturn(Status.ERROR);
        assertEquals("<span class=\"error\">ERROR</span>", servlet.statusLevelAsString(error));

        // Any unknown level should result in null.
        Status unknown = Mockito.mock(Status.class);
        Mockito.when(unknown.getEffectiveLevel()).thenReturn(999);
        assertNull(servlet.statusLevelAsString(unknown));
    }
}
