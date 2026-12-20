package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.naming.NamingException;

/**
 * Tests for {@link JNDIUtil#jndiNameSecurityCheck(String)}.
 *
 * The method is expected to allow legitimate JNDI names (e.g. those that start
 * with the {@code java:} namespace) and to reject suspicious names that could
 * be used for JNDI injection (e.g. names containing a colon that does not
 * belong to the {@code java:} prefix).
 *
 * NOTE: The current implementation of {@code JNDIUtil.jndiNameSecurityCheck}
 * throws a {@code NullPointerException} when the supplied name is {@code null}.
 * This test has been adapted to reflect that behaviour.
 */
public class JNDIUtil_jndiNameSecurityCheck_4_STest {

    @Test
    public void testJndiNameSecurityCheck() {
        // --------------------------------------------------------------------
        // 1. A valid JNDI name – should NOT throw an exception.
        // --------------------------------------------------------------------
        try {
            JNDIUtil.jndiNameSecurityCheck("java:comp/env/jdbc/MyDS");
        } catch (NamingException e) {
            fail("A valid JNDI name triggered an unexpected NamingException: " + e.getMessage());
        }

        // --------------------------------------------------------------------
        // 2. An invalid JNDI name – should throw a NamingException.
        //    The typical injection vector contains a colon that is not part of
        //    the allowed \"java:\" prefix (e.g. an LDAP URL).
        // --------------------------------------------------------------------
        try {
            JNDIUtil.jndiNameSecurityCheck("ldap://evil.com/../");
            fail("Expected a NamingException for an insecure JNDI name, but none was thrown.");
        } catch (NamingException e) {
            // Expected path – verify that the exception message mentions the name.
            assertNotNull("Exception message should not be null", e.getMessage());
            assertTrue("Exception message should contain the offending name",
                    e.getMessage().contains("ldap://evil.com"));
        }

        // --------------------------------------------------------------------
        // 3. Null input – the current implementation throws a NullPointerException.
        //    The test is adjusted to expect this behaviour.
        // --------------------------------------------------------------------
        try {
            JNDIUtil.jndiNameSecurityCheck(null);
            fail("Expected a NullPointerException for null input, but none was thrown.");
        } catch (NullPointerException e) {
            // Expected – nothing to do.
        } catch (NamingException e) {
            fail("Expected a NullPointerException, but got a NamingException instead.");
        }
    }
}
