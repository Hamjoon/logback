package ch.qos.logback.core.net;

import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link SMTPAppenderBase#getToList()}.
 */
public class SMTPAppenderBase_getToList_6_SDTest {

    @Test
    public void testGetToList() {
        // Create a real‑method mock of the abstract class. This gives us an instance
        // where concrete methods (including getToList) behave as in the original class,
        // while abstract methods are stubbed out by Mockito.
        SMTPAppenderBase<ILoggingEvent> appender =
                Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // By default, no "to" addresses have been configured, so the internal list
        // should be null (the contract of getToList before any configuration).
        assertNull("Expected getToList() to return null when no 'to' addresses are set",
                appender.getToList());
    }
}
