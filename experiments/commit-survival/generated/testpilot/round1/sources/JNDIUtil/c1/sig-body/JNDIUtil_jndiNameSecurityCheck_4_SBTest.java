package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import javax.naming.NamingException;

public class JNDIUtil_jndiNameSecurityCheck_4_SBTest {

    @Test
    public void testJndiNameSecurityCheck() {
        // ----- valid JNDI name (should NOT throw) -----
        try {
            JNDIUtil.jndiNameSecurityCheck("java:comp/env/jdbc/MyDS");
        } catch (NamingException e) {
            fail("Unexpected NamingException for a valid JNDI name: " + e.getMessage());
        }

        // ----- invalid JNDI name (should throw NamingException) -----
        String invalidName = "ldap://example.com";
        try {
            JNDIUtil.jndiNameSecurityCheck(invalidName);
            fail("Expected NamingException for an invalid JNDI name, but none was thrown.");
        } catch (NamingException e) {
            // Verify that the exception message contains the restriction message and the offending name
            assertThat(e.getMessage(), Matchers.containsString(JNDIUtil.RESTRICTION_MSG));
            assertThat(e.getMessage(), Matchers.containsString(invalidName));
        }
    }
}
