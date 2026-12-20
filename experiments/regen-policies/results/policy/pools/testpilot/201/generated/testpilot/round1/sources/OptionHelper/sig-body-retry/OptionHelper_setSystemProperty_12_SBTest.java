package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.security.Permission;
import java.util.PropertyPermission;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OptionHelper_setSystemProperty_12_SBTest {

    @Test
    public void testSetSystemProperty() throws Exception {
        // Arrange
        ContextAware mockContextAware = Mockito.mock(ContextAware.class);
        final String testKey = "OptionHelperTest.key";
        final String firstValue = "firstValue";
        final String secondValue = "secondValue";

        // Preserve any existing value and clean up after test
        String originalValue = System.getProperty(testKey);
        try {
            // -----------------------------------------------------------------
            // 1) Normal execution – property should be set and no error logged
            // -----------------------------------------------------------------
            OptionHelper.setSystemProperty(mockContextAware, testKey, firstValue);
            assertThat(System.getProperty(testKey), is(firstValue));
            Mockito.verify(mockContextAware, Mockito.never())
                   .addError(Mockito.anyString(), Mockito.any(Throwable.class));

            // -----------------------------------------------------------------
            // 2) Simulate SecurityException – addError should be invoked
            // -----------------------------------------------------------------
            // In modern JDKs System.setSecurityManager is deprecated and may throw
            // UnsupportedOperationException.  We therefore install a custom
            // SecurityManager via reflection, bypassing the deprecated API.
            SecurityManager originalSm = System.getSecurityManager();
            Field smField = System.class.getDeclaredField("security");
            smField.setAccessible(true);
            try {
                // Install a SecurityManager that denies write access to the test key
                smField.set(null, new SecurityManager() {
                    @Override
                    public void checkPermission(Permission perm) {
                        if (perm instanceof PropertyPermission) {
                            PropertyPermission pp = (PropertyPermission) perm;
                            if (pp.getName().equals(testKey) && pp.getActions().contains("write")) {
                                throw new SecurityException("Denied for testing");
                            }
                        }
                        // allow everything else
                    }

                    @Override
                    public void checkPermission(Permission perm, Object context) {
                        checkPermission(perm);
                    }
                });

                // Attempt to set the property again – should fail and log an error
                OptionHelper.setSystemProperty(mockContextAware, testKey, secondValue);

                // Property must remain unchanged
                assertThat(System.getProperty(testKey), is(firstValue));

                // Verify that an error was recorded with the expected key
                Mockito.verify(mockContextAware, Mockito.times(1))
                       .addError(Mockito.contains(testKey), Mockito.any(SecurityException.class));
            } finally {
                // Restore the original SecurityManager (or null)
                smField.set(null, originalSm);
            }

        } finally {
            // Clean up: restore original property value (or clear it)
            if (originalValue != null) {
                System.setProperty(testKey, originalValue);
            } else {
                System.clearProperty(testKey);
            }
        }
    }
}
