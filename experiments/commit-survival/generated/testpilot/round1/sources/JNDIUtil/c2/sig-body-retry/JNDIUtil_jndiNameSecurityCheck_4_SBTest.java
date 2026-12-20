package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.fail;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

import javax.naming.NamingException;

/**
 * Tests for {@link JNDIUtil#jndiNameSecurityCheck(String)}.
 */
public class JNDIUtil_jndiNameSecurityCheck_4_SBTest {

    @Test
    public void testJndiNameSecurityCheck() {
        // ----- a name that complies with the security rule -----
        // The JNDI java namespace constant is not publicly exposed; use the literal value.
        String validName = "java:" + "comp/env/jdbc/MyDB";
        try {
            JNDIUtil.jndiNameSecurityCheck(validName);
        } catch (NamingException e) {
            fail("Unexpected NamingException for a valid JNDI name: " + e.getMessage());
        }

        // ----- a name that violates the security rule -----
        String invalidName = "ldap://example.com";
        try {
            JNDIUtil.jndiNameSecurityCheck(invalidName);
            fail("Expected NamingException for an invalid JNDI name, but none was thrown.");
        } catch (NamingException e) {
            // The exception message should contain the restriction message plus the offending name.
            assertThat(e.getMessage(),
                    Matchers.containsString(JNDIUtil.RESTRICTION_MSG + invalidName));
        }
    }
}
