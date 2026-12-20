package ch.qos.logback.core.status;

import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ViewStatusMessagesServletBase#statusLevelAsString(Status)}.
 */
public class ViewStatusMessagesServletBase_statusLevelAsString_5_SBTest {

    @Test
    public void testStatusLevelAsString() {
        // Create a real‑method mock of the abstract servlet base so we can invoke the package‑private method.
        ViewStatusMessagesServletBase servletBase = Mockito.mock(ViewStatusMessagesServletBase.class,
                                                                Mockito.CALLS_REAL_METHODS);

        // INFO level
        Status infoStatus = Mockito.mock(Status.class);
        Mockito.when(infoStatus.getEffectiveLevel()).thenReturn(Status.INFO);
        assertEquals("INFO", servletBase.statusLevelAsString(infoStatus));

        // WARN level
        Status warnStatus = Mockito.mock(Status.class);
        Mockito.when(warnStatus.getEffectiveLevel()).thenReturn(Status.WARN);
        assertEquals("<span class=\"warn\">WARN</span>", servletBase.statusLevelAsString(warnStatus));

        // ERROR level
        Status errorStatus = Mockito.mock(Status.class);
        Mockito.when(errorStatus.getEffectiveLevel()).thenReturn(Status.ERROR);
        assertEquals("<span class=\"error\">ERROR</span>", servletBase.statusLevelAsString(errorStatus));

        // Unknown / default level – should return null
        Status unknownStatus = Mockito.mock(Status.class);
        Mockito.when(unknownStatus.getEffectiveLevel()).thenReturn(12345);
        assertNull(servletBase.statusLevelAsString(unknownStatus));
    }
}
