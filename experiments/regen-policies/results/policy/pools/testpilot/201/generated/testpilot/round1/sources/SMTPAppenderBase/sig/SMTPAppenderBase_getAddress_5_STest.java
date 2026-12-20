package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.mail.internet.InternetAddress;

/**
 * Tests for {@link SMTPAppenderBase#getAddress(String)}.
 */
public class SMTPAppenderBase_getAddress_5_STest {

    // Minimal concrete subclass to be able to instantiate the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected String getSubject(Object eventObject) {
            return "test-subject";
        }
    }

    @Test
    public void testGetAddress() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // 1. Valid e‑mail address
        InternetAddress valid = appender.getAddress("user@example.com");
        assertNotNull("Valid address should not be null", valid);
        assertEquals("user@example.com", valid.getAddress());

        // 2. Null input should yield null
        assertNull("Null input must return null", appender.getAddress(null));

        // 3. Empty string should be treated as invalid and return null
        assertNull("Empty string must return null", appender.getAddress(""));

        // 4. Malformed address should be handled gracefully and return null
        InternetAddress malformed = appender.getAddress("invalid@@example.com");
        assertNull("Malformed address must return null", malformed);
    }
}
