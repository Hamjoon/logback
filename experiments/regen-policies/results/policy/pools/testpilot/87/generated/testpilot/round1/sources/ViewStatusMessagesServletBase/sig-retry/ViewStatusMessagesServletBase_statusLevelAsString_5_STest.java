package ch.qos.logback.core.status;

import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Tests for {@link ViewStatusMessagesServletBase#statusLevelAsString(Status)}.
 */
public class ViewStatusMessagesServletBase_statusLevelAsString_5_STest {

    @Test
    public void testStatusLevelAsString() {
        // Create a concrete instance of the abstract base class,
        // providing a minimal implementation of the abstract method.
        ViewStatusMessagesServletBase base = new ViewStatusMessagesServletBase() {
            @Override
            public String getPageTitle(HttpServletRequest request,
                                       HttpServletResponse response) {
                // The title is irrelevant for this test.
                return "";
            }
        };

        // null argument should yield empty string
        assertEquals("", base.statusLevelAsString(null));

        // INFO level
        Status info = Mockito.mock(Status.class);
        Mockito.when(info.getLevel()).thenReturn(Status.INFO);
        assertEquals("INFO", base.statusLevelAsString(info));

        // WARN level
        Status warn = Mockito.mock(Status.class);
        Mockito.when(warn.getLevel()).thenReturn(Status.WARN);
        assertEquals("WARN", base.statusLevelAsString(warn));

        // ERROR level
        Status error = Mockito.mock(Status.class);
        Mockito.when(error.getLevel()).thenReturn(Status.ERROR);
        assertEquals("ERROR", base.statusLevelAsString(error));

        // Unknown level should return empty string
        Status unknown = Mockito.mock(Status.class);
        Mockito.when(unknown.getLevel()).thenReturn(999);
        assertEquals("", base.statusLevelAsString(unknown));
    }
}
