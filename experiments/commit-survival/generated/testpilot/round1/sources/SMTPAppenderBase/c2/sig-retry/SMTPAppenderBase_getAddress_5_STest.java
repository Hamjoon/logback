package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Tests for {@link SMTPAppenderBase#getAddress(String)}.
 */
public class SMTPAppenderBase_getAddress_5_STest {

    /**
     * A concrete subclass that exposes the protected {@code getAddress} method for testing
     * and satisfies the abstract contract of {@link SMTPAppenderBase}.
     */
    private static class TestableSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public Layout<Object> getSubjectLayout() {
            // Not needed for this test.
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Not needed for this test – return {@code null} to satisfy the abstract method.
            return null;
        }

        /**
         * Delegates to the protected method in the superclass.
         *
         * @param addressStr the address string to be parsed
         * @return the {@code InternetAddress} instance (as {@code Object} to avoid a compile‑time
         * dependency on {@code javax.mail.internet.InternetAddress})
         */
        public Object callGetAddress(String addressStr) {
            return super.getAddress(addressStr);
        }
    }

    /**
     * Helper that extracts the {@code address} field from an {@code InternetAddress}
     * instance via reflection.
     */
    private static String getAddress(Object internetAddress) throws Exception {
        Method m = internetAddress.getClass().getMethod("getAddress");
        return (String) m.invoke(internetAddress);
    }

    /**
     * Helper that extracts the {@code personal} field from an {@code InternetAddress}
     * instance via reflection.
     */
    private static String getPersonal(Object internetAddress) throws Exception {
        Method m = internetAddress.getClass().getMethod("getPersonal");
        return (String) m.invoke(internetAddress);
    }

    @Test
    public void testGetAddress() throws Exception {
        TestableSMTPAppender appender = new TestableSMTPAppender();

        // 1. Simple valid address
        Object addr1 = appender.callGetAddress("user@example.com");
        assertNotNull("Address should not be null for a valid simple address", addr1);
        assertEquals("user@example.com", getAddress(addr1));

        // 2. Address with personal name
        Object addr2 = appender.callGetAddress("John Doe <john@example.com>");
        assertNotNull("Address should not be null for a valid address with personal name", addr2);
        assertEquals("john@example.com", getAddress(addr2));
        assertEquals("John Doe", getPersonal(addr2));

        // 3. Null input should yield null
        Object addr3 = appender.callGetAddress(null);
        assertNull("Address should be null when input is null", addr3);

        // 4. Empty (or whitespace) input should yield null
        Object addr4 = appender.callGetAddress("   ");
        assertNull("Address should be null when input is empty or whitespace", addr4);
    }
}
