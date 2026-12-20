package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;

import java.lang.reflect.Method;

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
    public void testGetAddress() throws Exception {
        // Create a concrete subclass that exposes the protected getAddress method
        // and implements the abstract makeNewToPatternLayout method.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op – we only need the class for testing getAddress
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // not needed for this test – return null
                return null;
            }

            // expose the protected method for the test
            public Object exposeGetAddress(String s) {
                return getAddress(s);
            }
        };

        // -----------------------------------------------------------------
        // 1. Simple valid address
        // -----------------------------------------------------------------
        Object addr1 = appender.exposeGetAddress("test@example.com");
        assertNotNull("Simple valid address should not be null", addr1);
        assertEquals("test@example.com", invokeStringMethod(addr1, "getAddress"));

        // -----------------------------------------------------------------
        // 2. Valid address with personal name
        // -----------------------------------------------------------------
        Object addr2 = appender.exposeGetAddress("John Doe <john.doe@example.com>");
        assertNotNull("Address with personal name should not be null", addr2);
        assertEquals("john.doe@example.com", invokeStringMethod(addr2, "getAddress"));
        assertEquals("John Doe", invokeStringMethod(addr2, "getPersonal"));

        // -----------------------------------------------------------------
        // 3. Null input – should return null
        // -----------------------------------------------------------------
        Object addrNull = appender.exposeGetAddress(null);
        assertNull("Null input should yield null", addrNull);

        // -----------------------------------------------------------------
        // 4. Empty string – should be treated as invalid and return null
        // -----------------------------------------------------------------
        Object addrEmpty = appender.exposeGetAddress("");
        assertNull("Empty string should yield null", addrEmpty);

        // -----------------------------------------------------------------
        // 5. Malformed address – should be treated as invalid and return null
        // -----------------------------------------------------------------
        Object addrBad = appender.exposeGetAddress("invalid@@example.com");
        assertNull("Malformed address should yield null", addrBad);
    }

    /**
     * Helper that uses reflection to invoke a no‑arg method returning {@link String}
     * on the supplied object.
     *
     * @param target    the object (expected to be a javax.mail.internet.InternetAddress)
     * @param methodName the name of the method to invoke (e.g., "getAddress")
     * @return the String result of the method call
     * @throws Exception if reflection fails
     */
    private static String invokeStringMethod(Object target, String methodName) throws Exception {
        Method m = target.getClass().getMethod(methodName);
        Object result = m.invoke(target);
        return (String) result;
    }
}
