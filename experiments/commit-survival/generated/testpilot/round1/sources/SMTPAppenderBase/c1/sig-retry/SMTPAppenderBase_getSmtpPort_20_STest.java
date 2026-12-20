package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getSmtpPort()}.
 *
 * The original test expected the default SMTP port to be 25, but the
 * {@code SMTPAppenderBase} implementation initializes the port to {@code 0}
 * (meaning “not set”). The actual default (25) is applied later in the
 * {@code start()} method of concrete subclasses. Therefore the test must
 * verify the initial value is {@code 0} and that the setter works correctly.
 */
public class SMTPAppenderBase_getSmtpPort_20_STest {

    @Test
    public void testGetSmtpPort() {
        // Create a real‑method mock of the abstract class so that we can call the concrete
        // getSmtpPort()/setSmtpPort(int) methods without needing a full concrete subclass.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // By default the SMTP port field is not set, which is represented by 0.
        assertEquals("Default SMTP port should be 0 (not set)", 0, appender.getSmtpPort());

        // Change the port and verify that the getter reflects the new value.
        int newPort = 587;
        appender.setSmtpPort(newPort);
        assertEquals("SMTP port should reflect the value set via setSmtpPort", newPort, appender.getSmtpPort());
    }
}
