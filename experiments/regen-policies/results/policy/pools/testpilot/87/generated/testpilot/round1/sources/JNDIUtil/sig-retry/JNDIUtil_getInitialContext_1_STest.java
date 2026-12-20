package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import javax.naming.Context;
import javax.naming.NamingException;

import static org.junit.Assert.assertNull;

/**
 * Tests for {@link JNDIUtil#getInitialContext()}.
 *
 * The test verifies that when JNDI is explicitly disabled via the
 * {@code logback.disableJndi} system property (defined in {@link JNDIUtil#JNDI_DISABLED}),
 * the utility method returns {@code null} instead of attempting to create an
 * {@link InitialContext}. This behavior is important because creating a real
 * JNDI {@link Context} would require a JNDI environment which is not present
 * during unit testing.
 */
public class JNDIUtil_getInitialContext_1_STest {

    @Test
    public void testGetInitialContext_whenJndiDisabled_returnsNull() throws NamingException {
        // Preserve any existing value of the property so we can restore it after the test.
        final String propName = JNDIUtil.JNDI_DISABLED;   // <-- use the constant defined in JNDIUtil
        final String originalValue = System.getProperty(propName);

        try {
            // Disable JNDI for this test.
            System.setProperty(propName, "true");

            // Invoke the method under test.
            Context ctx = JNDIUtil.getInitialContext();

            // Verify that the method returns null when JNDI is disabled.
            assertNull("Expected null Context when JNDI is disabled via system property", ctx);
        } finally {
            // Restore the original system property state to avoid side‑effects on other tests.
            if (originalValue != null) {
                System.setProperty(propName, originalValue);
            } else {
                System.clearProperty(propName);
            }
        }
    }
}
