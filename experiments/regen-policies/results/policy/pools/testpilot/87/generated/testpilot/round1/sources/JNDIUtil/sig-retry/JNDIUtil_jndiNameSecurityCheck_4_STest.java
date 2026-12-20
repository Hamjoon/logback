package ch.qos.logback.core.util;

import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.fail;
import javax.naming.NamingException;

/**
 * Tests for {@link JNDIUtil#jndiNameSecurityCheck(String)}.
 * The test verifies that a benign JNDI name passes the security check
 * while obviously unsafe names trigger a {@link NamingException}.
 */
public class JNDIUtil_jndiNameSecurityCheck_4_STest {

    @Test
    public void testJndiNameSecurityCheck() {
        // -----------------------------------------------------------------
        // 1. A well‑formed, simple name must NOT cause an exception.
        // -----------------------------------------------------------------
        // According to JNDIUtil's implementation a valid name must start with
        // the "java:" namespace.  Use a minimal, safe name that satisfies this.
        try {
            JNDIUtil.jndiNameSecurityCheck("java:comp/env/mySafeJndiName");
        } catch (Exception e) {
            fail("Unexpected exception for a safe JNDI name: " + e);
        }

        // -----------------------------------------------------------------
        // 2. Names that contain characters or patterns that could be used
        //    for JNDI injection must cause a NamingException.
        // -----------------------------------------------------------------
        String[] unsafeNames = {
                "ldap://evil.com",          // URL‑like pattern
                "java:comp/env/../secret", // path‑traversal pattern
                "bad/name",                // missing java: prefix + forward slash
                "bad\\name",               // missing java: prefix + backslash
                "java:comp/env/jndi?param" // query‑string style
        };

        for (String unsafe : unsafeNames) {
            try {
                JNDIUtil.jndiNameSecurityCheck(unsafe);
                fail("Expected NamingException for unsafe JNDI name: " + unsafe);
            } catch (NamingException e) {
                // Expected outcome – the security check correctly rejected the name.
            } catch (Exception e) {
                fail("Expected NamingException but got a different exception for name '" 
                        + unsafe + "': " + e);
            }
        }
    }
}
