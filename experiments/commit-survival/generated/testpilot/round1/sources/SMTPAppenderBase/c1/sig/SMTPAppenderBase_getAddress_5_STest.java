package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import javax.mail.internet.InternetAddress;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getAddress_5_STest {

    /**
     * Tests {@link SMTPAppenderBase#getAddress(String)} for a variety of inputs:
     * <ul>
     *   <li>valid simple address</li>
     *   <li>valid address with personal name</li>
     *   <li>null input</li>
     *   <li>empty string</li>
     *   <li>malformed address</li>
     * </ul>
     * All assertions are performed inside a single @Test method as required.
     */
    @Test
    public void testGetAddress() {
        // Create a concrete subclass that exposes the protected getAddress method.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op – we only need the class for testing getAddress
            }

            // expose the protected method for the test
            InternetAddress exposeGetAddress(String s) {
                return getAddress(s);
            }
        };

        // 1. Simple valid address
        InternetAddress addr1 = appender.exposeGetAddress("test@example.com");
        assertNotNull("Simple valid address should not be null", addr1);
        assertEquals("test@example.com", addr1.getAddress());

        // 2. Valid address with personal name
        InternetAddress addr2 = appender.exposeGetAddress("John Doe <john.doe@example.com>");
        assertNotNull("Address with personal name should not be null", addr2);
        assertEquals("john.doe@example.com", addr2.getAddress());
        assertEquals("John Doe", addr2.getPersonal());

        // 3. Null input – should return null
        InternetAddress addrNull = appender.exposeGetAddress(null);
        assertNull("Null input should yield null", addrNull);

        // 4. Empty string – should be treated as invalid and return null
        InternetAddress addrEmpty = appender.exposeGetAddress("");
        assertNull("Empty string should yield null", addrEmpty);

        // 5. Malformed address – should be treated as invalid and return null
        InternetAddress addrBad = appender.exposeGetAddress("invalid@@example.com");
        assertNull("Malformed address should yield null", addrBad);
    }
}
