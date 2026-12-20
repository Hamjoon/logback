package ch.qos.logback.core.status;

import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Tests the {@code statusLevelAsString(Status)} method of
 * {@link ViewStatusMessagesServletBase}.
 *
 * The method should return:
 * <ul>
 *   <li>"INFO" for {@link Status#INFO}</li>
 *   <li>"<span class=\"warn\">WARN</span>" for {@link Status#WARN}</li>
 *   <li>"<span class=\"error\">ERROR</span>" for {@link Status#ERROR}</li>
 *   <li>{@code null} for any other level</li>
 * </ul>
 */
public class ViewStatusMessagesServletBase_statusLevelAsString_5_SBTest {

    /**
     * Verifies that {@code statusLevelAsString} returns the correct HTML
     * representation for each defined status level and {@code null} for an
     * unknown level.
     */
    @Test
    public void testStatusLevelAsString() {
        // Create a minimal concrete subclass of the abstract base class.
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            @Override
            protected StatusManager getStatusManager() {
                // Not needed for this test.
                return null;
            }

            @Override
            protected String getPageTitle(HttpServletRequest request, HttpServletResponse response) {
                return null;
            }

            @Override
            protected String getPageHeader(HttpServletRequest request, HttpServletResponse response) {
                return null;
            }

            @Override
            protected String getPageFooter(HttpServletRequest request, HttpServletResponse response) {
                return null;
            }
        };

        // INFO level
        Status infoStatus = Mockito.mock(Status.class);
        Mockito.when(infoStatus.getEffectiveLevel()).thenReturn(Status.INFO);
        assertEquals("INFO", servlet.statusLevelAsString(infoStatus));

        // WARN level
        Status warnStatus = Mockito.mock(Status.class);
        Mockito.when(warnStatus.getEffectiveLevel()).thenReturn(Status.WARN);
        assertEquals("<span class=\"warn\">WARN</span>", servlet.statusLevelAsString(warnStatus));

        // ERROR level
        Status errorStatus = Mockito.mock(Status.class);
        Mockito.when(errorStatus.getEffectiveLevel()).thenReturn(Status.ERROR);
        assertEquals("<span class=\"error\">ERROR</span>", servlet.statusLevelAsString(errorStatus));

        // Unknown level (e.g., -1)
        Status unknownStatus = Mockito.mock(Status.class);
        Mockito.when(unknownStatus.getEffectiveLevel()).thenReturn(-1);
        assertNull(servlet.statusLevelAsString(unknownStatus));
    }
}
