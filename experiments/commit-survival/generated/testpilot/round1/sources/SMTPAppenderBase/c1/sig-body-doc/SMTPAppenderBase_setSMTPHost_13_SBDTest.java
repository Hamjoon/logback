package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#setSMTPHost(String)}.
 */
public class SMTPAppenderBase_setSMTPHost_13_SBDTest {

    /**
     * Verifies that {@code setSMTPHost} stores the supplied host name and that
     * {@code getSmtpHost} returns the same value. The test also checks that a
     * {@code null} argument is accepted and reflected by the getter.
     */
    @Test
    public void testSetSMTPHost() {
        // Create a real‑method mock of the abstract class so that we can invoke
        // the concrete setter/getter while leaving abstract methods unimplemented.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // 1. Normal (non‑null) host name
        String host = "mail.example.com";
        appender.setSMTPHost(host);
        assertEquals("The SMTP host should be stored unchanged", host, appender.getSmtpHost());

        // 2. Null host name – the implementation should simply store null
        appender.setSMTPHost(null);
        assertNull("The SMTP host should be null after setting null", appender.getSmtpHost());
    }
}
