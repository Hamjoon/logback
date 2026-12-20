package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setSMTPPort(int)}.
 */
public class SMTPAppenderBase_setSMTPPort_17_SDTest {

    @Test
    public void testSetSMTPPort() throws Exception {
        // Create a real‑method mock of the abstract class. All concrete methods (including setSMTPPort)
        // will be executed, while abstract methods are left as no‑ops.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>)
                Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Choose a non‑default port value.
        int expectedPort = 587;
        appender.setSMTPPort(expectedPort);

        // Verify that the internal field was updated.
        Field portField = SMTPAppenderBase.class.getDeclaredField("smtpPort");
        portField.setAccessible(true);
        int actualPort = (int) portField.get(appender);

        assertEquals("SMTP port should be set to the value passed to setSMTPPort()", expectedPort, actualPort);
    }
}
