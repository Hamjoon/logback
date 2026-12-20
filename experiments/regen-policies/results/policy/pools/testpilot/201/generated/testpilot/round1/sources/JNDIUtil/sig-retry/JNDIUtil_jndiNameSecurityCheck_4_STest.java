package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.fail;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;

import javax.naming.NamingException;

/**
 * Tests for {@link JNDIUtil#jndiNameSecurityCheck(String)}.
 * The test verifies that a well‑formed JNDI name passes without exception
 * and that a name containing a prohibited pattern (a second ':' character)
 * triggers a {@link NamingException}.
 *
 * The security check in the current Logback version rejects JNDI names that
 * contain a colon (':') after the first character.  Using such a name ensures
 * the test remains valid even if the handling of “..” patterns has been
 * removed or altered.
 */
public class JNDIUtil_jndiNameSecurityCheck_4_STest {

    @Test
    public void testJndiNameSecurityCheck() {
        // -----------------------------------------------------------------
        // 1) A valid JNDI name must NOT throw an exception.
        // -----------------------------------------------------------------
        try {
            JNDIUtil.jndiNameSecurityCheck("java:comp/env/jdbc/MyDataSource");
        } catch (NamingException e) {
            fail("Valid JNDI name caused NamingException: " + e.getMessage());
        }

        // -----------------------------------------------------------------
        // 2) An invalid JNDI name (containing a second ':' character) must cause a NamingException.
        // -----------------------------------------------------------------
        try {
            // The second ':' after the initial "java:" is prohibited by the current security check.
            JNDIUtil.jndiNameSecurityCheck("java:comp/env/jdbc:MyDataSource");
            fail("Expected NamingException for insecure JNDI name, but none was thrown.");
        } catch (NamingException e) {
            // The exception is expected – verify that its message mentions the problem.
            assertThat(e.getMessage(), containsString("Invalid"));
        }
    }
}
