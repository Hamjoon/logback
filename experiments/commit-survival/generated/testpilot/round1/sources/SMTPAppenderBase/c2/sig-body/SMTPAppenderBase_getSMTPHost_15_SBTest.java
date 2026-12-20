package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getSMTPHost()}.
 */
public class SMTPAppenderBase_getSMTPHost_15_SBTest {

    @Test
    public void testGetSMTPHost() {
        // Create a real‑method mock of the abstract class.
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // By default the host should be null.
        assertNull("SMTP host should be null before it is set", appender.getSMTPHost());

        // Set a host and verify that the getter returns the same value.
        String expectedHost = "smtp.example.com";
        appender.setSMTPHost(expectedHost);
        assertEquals("SMTP host getter should return the value set via the setter",
                     expectedHost, appender.getSMTPHost());
    }
}
