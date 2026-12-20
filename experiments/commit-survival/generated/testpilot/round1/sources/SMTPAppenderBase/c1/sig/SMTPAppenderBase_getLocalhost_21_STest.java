package ch.qos.logback.core.net;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getLocalhost()}.
 */
public class SMTPAppenderBase_getLocalhost_21_STest {

    @SuppressWarnings("unchecked")
    @Test
    public void testGetLocalhost() {
        // Create a mock that calls real methods for non‑abstract behavior.
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>)
                Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // 1. When no explicit localhost is set, the method should fall back to
        //    OptionHelper.getLocalHostName().
        String expectedDefault = OptionHelper.getLocalHostName();
        assertEquals("Default localhost should be the system host name",
                expectedDefault, appender.getLocalhost());

        // 2. After setting a custom localhost, the getter must return that value.
        String customHost = "my.custom.host";
        appender.setLocalhost(customHost);
        assertEquals("Getter should return the explicitly set localhost",
                customHost, appender.getLocalhost());
    }
}
