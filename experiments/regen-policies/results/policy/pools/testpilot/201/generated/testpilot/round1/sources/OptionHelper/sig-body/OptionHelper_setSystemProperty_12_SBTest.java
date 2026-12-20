package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.security.Permission;
import java.util.PropertyPermission;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OptionHelper_setSystemProperty_12_SBTest {

    @Test
    public void testSetSystemProperty() {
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
            SecurityManager originalSm = System.getSecurityManager();
            try {
                System.setSecurityManager(new SecurityManager() {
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
                // Restore original security manager
                System.setSecurityManager(originalSm);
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
