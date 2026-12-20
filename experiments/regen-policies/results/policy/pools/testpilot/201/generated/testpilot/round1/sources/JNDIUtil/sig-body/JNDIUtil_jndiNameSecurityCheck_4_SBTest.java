package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.fail;
import static org.junit.Assert.assertThat;
import org.hamcrest.Matchers;
import javax.naming.NamingException;

public class JNDIUtil_jndiNameSecurityCheck_4_SBTest {

    @Test
    public void testJndiNameSecurityCheck() {
        // ----- valid JNDI name (should NOT throw) -----
        try {
            // any name that starts with the required java: namespace is acceptable
            String validName = JNDIUtil.JNDI_JAVA_NAMESPACE + "comp/env/jdbc/MyDS";
            JNDIUtil.jndiNameSecurityCheck(validName);
        } catch (NamingException e) {
            fail("Unexpected NamingException for a valid JNDI name: " + e.getMessage());
        }

        // ----- invalid JNDI name (should throw NamingException) -----
        String invalidName = "ldap://example.com/resource";
        try {
            JNDIUtil.jndiNameSecurityCheck(invalidName);
            fail("Expected NamingException was not thrown for an invalid JNDI name.");
        } catch (NamingException e) {
            // Verify that the exception message contains both the restriction message and the offending name
            assertThat(e.getMessage(), Matchers.containsString(JNDIUtil.RESTRICTION_MSG));
            assertThat(e.getMessage(), Matchers.containsString(invalidName));
        }
    }
}
