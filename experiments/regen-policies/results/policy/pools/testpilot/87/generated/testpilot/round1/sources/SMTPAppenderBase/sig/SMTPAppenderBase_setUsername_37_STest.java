package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#setUsername(String)}.
 */
public class SMTPAppenderBase_setUsername_37_STest {

    @Test
    public void testSetUsername() {
        // Create a real‑method mock of the abstract class so that concrete methods
        // (like setUsername / getUsername) are executed while abstract methods are stubbed.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // 1. Normal non‑null value
        String user = "testUser";
        appender.setUsername(user);
        assertEquals("Username should be stored unchanged", user, appender.getUsername());

        // 2. Null value – the field should become null
        appender.setUsername(null);
        assertNull("Username should be null after setting null", appender.getUsername());

        // 3. Empty string – should be stored as‑is
        appender.setUsername("");
        assertEquals("Empty username should be stored as empty string", "", appender.getUsername());
    }
}
