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
 * while names containing suspicious characters ("/", "\\", "..") cause a
 * {@link NamingException} to be thrown.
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
        String[] illegalNames = {
                "java:comp/env/../jdbc",   // contains ".."
                "java:comp/env/jdbc/MyDS/", // contains trailing "/"
                "java:comp\\env\\jdbc"      // contains backslash "\"
        };

        for (String illegal : illegalNames) {
            try {
                JNDIUtil.jndiNameSecurityCheck(illegal);
                fail("Expected NamingException for illegal JNDI name: " + illegal);
            } catch (NamingException e) {
                // Expected path – optionally verify that the message mentions the name.
                assertThat(e.getMessage(), Matchers.containsString(illegal));
            }
        }
    }
}
