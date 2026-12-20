package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.subst.NodeToStringTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.security.Permission;

/**
 * Tests for {@link OptionHelper#getEnv(String)}.
 */
public class OptionHelper_getEnv_9_SBTest {

    @Test
    public void testGetEnv() {
        // Preserve the original SecurityManager so we can restore it after the test.
        SecurityManager originalSecurityManager = System.getSecurityManager();

        // Install a SecurityManager that denies any getenv permission.
        SecurityManager denyingSecurityManager = new SecurityManager() {
            @Override
            public void checkPermission(Permission perm) {
                // System.getenv triggers a RuntimePermission named "getenv.<key>"
                if (perm instanceof RuntimePermission && perm.getName().startsWith("getenv.")) {
                    throw new SecurityException("Access to environment variables is denied for testing");
                }
                // Allow all other permissions.
            }

            @Override
            public void checkPermission(Permission perm, Object context) {
                checkPermission(perm);
            }
        };

        try {
            System.setSecurityManager(denyingSecurityManager);
            // When the SecurityManager blocks getenv, OptionHelper.getEnv should return null.
            String result = OptionHelper.getEnv("ANY_RANDOM_KEY_THAT_DOES_NOT_MATTER");
            assertNull("OptionHelper.getEnv should return null when a SecurityException is thrown", result);
        } finally {
            // Restore the original SecurityManager to avoid side‑effects on other tests.
            System.setSecurityManager(originalSecurityManager);
        }
    }
}
