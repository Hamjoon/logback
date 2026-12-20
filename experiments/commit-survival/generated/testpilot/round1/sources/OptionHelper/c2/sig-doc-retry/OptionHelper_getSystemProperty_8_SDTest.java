package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

import java.security.Permission;

/**
 * Fixed test for {@link OptionHelper#getSystemProperty(String, String)}.
 *
 * <p>The original test tried to install a custom {@link SecurityManager} to provoke a
 * {@link SecurityException}.  Since Java 17 the {@code SecurityManager} API is deprecated
 * and in recent JDK releases (e.g. JDK 21) {@code System.setSecurityManager} throws an
 * {@link UnsupportedOperationException}.  The test is therefore adapted to run the
 * security‑manager part only when it is actually supported; otherwise the test simply
 * verifies the normal behaviour.</p>
 */
public class OptionHelper_getSystemProperty_8_SDTest {

    @Test
    public void testGetSystemProperty() {
        final String key = "optionhelper.test.key";
        final String defaultValue = "default";

        // Ensure the property is not set.
        System.clearProperty(key);
        // 1. When the property is absent, the default value should be returned.
        assertEquals(defaultValue, OptionHelper.getSystemProperty(key, defaultValue));

        // 2. When the property is present, its value should be returned.
        final String actualValue = "value";
        System.setProperty(key, actualValue);
        assertEquals(actualValue, OptionHelper.getSystemProperty(key, defaultValue));
        System.clearProperty(key);

        // 3. When a SecurityException is thrown while accessing the property,
        //    OptionHelper must absorb it and return the default value.
        //    This part is executed only if the runtime permits installing a SecurityManager.
        final SecurityManager originalSM = System.getSecurityManager();

        class DenySM extends SecurityManager {
            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPropertyAccess(String k) {
                if (key.equals(k)) {
                    throw new SecurityException("Access denied for key: " + k);
                }
            }
        }

        boolean smInstalled = false;
        try {
            System.setSecurityManager(new DenySM());
            smInstalled = true;
        } catch (UnsupportedOperationException | SecurityException ignored) {
            // The platform does not allow installing a SecurityManager.
            // In this case we simply skip the security‑exception scenario.
        }

        if (smInstalled) {
            try {
                // Even if we set the property, the custom SecurityManager will block access.
                System.setProperty(key, actualValue);
                assertEquals("When access is denied, the default value must be returned",
                        defaultValue,
                        OptionHelper.getSystemProperty(key, defaultValue));
            } finally {
                // Restore the original security manager and clean up the property.
                System.setSecurityManager(originalSM);
                System.clearProperty(key);
            }
        } else {
            // No SecurityManager could be installed – the earlier assertions already
            // verified the normal behaviour, so we just ensure the property is clean.
            System.clearProperty(key);
        }
    }
}
