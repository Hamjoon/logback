package ch.qos.logback.core.status;

import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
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
        // Create a concrete instance of the abstract class by providing a minimal implementation
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            @Override
            protected String getPageTitle(HttpServletRequest request, HttpServletResponse response) {
                // The title is irrelevant for this test
                return "dummy";
            }
        };

        // INFO level
        Status infoStatus = Mockito.mock(Status.class);
        Mockito.when(infoStatus.getLevel()).thenReturn(Status.INFO);
        assertEquals("INFO", servlet.statusLevelAsString(infoStatus));

        // WARN level
        Status warnStatus = Mockito.mock(Status.class);
        Mockito.when(warnStatus.getLevel()).thenReturn(Status.WARN);
        assertEquals("WARN", servlet.statusLevelAsString(warnStatus));

        // ERROR level
        Status errorStatus = Mockito.mock(Status.class);
        Mockito.when(errorStatus.getLevel()).thenReturn(Status.ERROR);
        assertEquals("ERROR", servlet.statusLevelAsString(errorStatus));

        // Unknown / unexpected level
        Status unknownStatus = Mockito.mock(Status.class);
        Mockito.when(unknownStatus.getLevel()).thenReturn(999);
        assertEquals("UNKNOWN", servlet.statusLevelAsString(unknownStatus));
    }
}
