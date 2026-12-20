package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link SMTPAppenderBase#setFrom(String)}.
 * The test creates a real‑method mock of the abstract {@code SMTPAppenderBase}
 * class, invokes {@code setFrom} with different inputs and verifies that the
 * internal {@code from} property is updated accordingly via the public
 * {@code getFrom()} accessor.
 */
public class SMTPAppenderBase_setFrom_11_SDTest {

    @Test
    public void testSetFrom() {
        // Create a mock that calls real methods for the abstract class.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // 1. Normal, non‑null e‑mail address.
        String address = "sender@example.com";
        appender.setFrom(address);
        assertEquals("The from address should be stored unchanged", address, appender.getFrom());

        // 2. Null value – the field should be cleared.
        appender.setFrom(null);
        assertNull("The from address should be null after setting null", appender.getFrom());

        // 3. Empty string – according to Logback's implementation this is treated as null.
        appender.setFrom("");
        assertNull("An empty from address should be treated as null", appender.getFrom());
    }
}
