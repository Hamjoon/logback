package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.mail.internet.InternetAddress;

/**
 * Tests for {@link SMTPAppenderBase#getAddress(String)}.
 */
public class SMTPAppenderBase_getAddress_5_STest {

    /**
     * A concrete subclass that exposes the protected {@code getAddress} method for testing.
     */
    private static class TestableSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        public Layout<Object> getSubjectLayout() {
            // Not needed for this test.
            return null;
        }

        /**
         * Delegates to the protected method in the superclass.
         */
        public InternetAddress callGetAddress(String addressStr) {
            return super.getAddress(addressStr);
        }
    }

    @Test
    public void testGetAddress() {
        TestableSMTPAppender appender = new TestableSMTPAppender();

        // 1. Simple valid address
        InternetAddress addr1 = appender.callGetAddress("user@example.com");
        assertNotNull("Address should not be null for a valid simple address", addr1);
        assertEquals("user@example.com", addr1.getAddress());

        // 2. Address with personal name
        InternetAddress addr2 = appender.callGetAddress("John Doe <john@example.com>");
        assertNotNull("Address should not be null for a valid address with personal name", addr2);
        assertEquals("john@example.com", addr2.getAddress());
        assertEquals("John Doe", addr2.getPersonal());

        // 3. Null input should yield null
        InternetAddress addr3 = appender.callGetAddress(null);
        assertNull("Address should be null when input is null", addr3);

        // 4. Empty (or whitespace) input should yield null
        InternetAddress addr4 = appender.callGetAddress("   ");
        assertNull("Address should be null when input is empty or whitespace", addr4);
    }
}
