package ch.qos.logback.core.util;

import org.junit.Test;

import javax.naming.NamingException;

import static org.junit.Assert.*;

public class JNDIUtil_jndiNameSecurityCheck_4_SBTest {

    @Test
    public void testJndiNameSecurityCheck() {
        // ----- valid JNDI name -------------------------------------------------
        // The method should silently accept names that start with the required namespace.
        try {
            // Use the literal namespace expected by JNDIUtil (e.g., "java:")
            JNDIUtil.jndiNameSecurityCheck("java:comp/env/jdbc/MyDS");
        } catch (NamingException e) {
            fail("Unexpected NamingException for a valid JNDI name: " + e.getMessage());
        }

        // ----- invalid JNDI name -----------------------------------------------
        // Names that do not start with the required namespace must cause a NamingException.
        String invalidName = "ldap://example.com";

        try {
            JNDIUtil.jndiNameSecurityCheck(invalidName);
            fail("Expected NamingException for an invalid JNDI name, but none was thrown.");
        } catch (NamingException e) {
            // The exception message should be the restriction message followed by the offending name.
            assertEquals(JNDIUtil.RESTRICTION_MSG + invalidName, e.getMessage());
        }
    }
}
