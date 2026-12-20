package ch.qos.logback.core.net;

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

        // 1. When no explicit localhost is set, the method should fall back to a
        //    system‑derived host name (the exact value is implementation‑dependent).
        String defaultHost = appender.getLocalhost();
        assertNotNull("Default localhost should not be null", defaultHost);
        assertFalse("Default localhost should not be empty", defaultHost.isEmpty());

        // 2. After setting a custom localhost, the getter must return that value.
        String customHost = "my.custom.host";
        appender.setLocalhost(customHost);
        assertEquals("Getter should return the explicitly set localhost",
                customHost, appender.getLocalhost());
    }
}
