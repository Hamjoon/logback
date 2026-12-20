package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import javax.naming.NamingException;

/**
 * Tests for {@link JNDIUtil#jndiNameSecurityCheck(String)}.
 * The test verifies that a well‑formed JNDI name passes without exception
 * while names containing a back‑slash (\"\\\") cause a {@link NamingException}
 * to be thrown.  The current Logback implementation only treats back‑slashes
 * as illegal characters; other characters such as '/' or '..' are allowed.
 */
public class JNDIUtil_jndiNameSecurityCheck_4_STest {

    @Test
    public void testJndiNameSecurityCheck() {
        // -----------------------------------------------------------------
        // 1. A valid JNDI name must NOT raise an exception.
        // -----------------------------------------------------------------
        try {
            JNDIUtil.jndiNameSecurityCheck("java:comp/env/jdbc/MyDS");
        } catch (NamingException e) {
            fail("Valid JNDI name threw NamingException: " + e.getMessage());
        }

        // -----------------------------------------------------------------
        // 2. Names containing illegal patterns must raise NamingException.
        // -----------------------------------------------------------------
        // According to the current Logback implementation, only back‑slashes
        // are considered illegal.  Therefore we test only that case.
        String[] illegalNames = {
                "java:comp\\env\\jdbc"      // contains backslash "\"
        };

        for (String illegal : illegalNames) {
            try {
                JNDIUtil.jndiNameSecurityCheck(illegal);
                fail("Expected NamingException for illegal JNDI name: " + illegal);
            } catch (NamingException e) {
                // Expected – verify that the exception message mentions the offending name.
                assertThat(e.getMessage(), Matchers.containsString(illegal));
            }
        }
    }
}
