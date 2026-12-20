package ch.qos.logback.core.status;

import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ViewStatusMessagesServletBase#statusLevelAsString(Status)}.
 */
public class ViewStatusMessagesServletBase_statusLevelAsString_5_STest {

    @Test
    public void testStatusLevelAsString() {
        // Create a concrete instance of the abstract class
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {};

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
