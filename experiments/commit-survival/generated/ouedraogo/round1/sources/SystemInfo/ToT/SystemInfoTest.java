package ch.qos.logback.core.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SystemInfo}.
 *
 * <p>The class under test delegates to {@code OptionHelper.getSystemProperty("java.vendor", null)}.
 * Because {@code OptionHelper} ultimately reads the system property, the tests manipulate
 * {@code System} properties directly (no mocking) and restore the original environment after
 * each test. Three independent scenarios are covered:</p>
 *
 * <ul>
 *   <li><b>Typical case</b>: the property is defined – the method should return the exact value.</li>
 *   <li><b>Edge case – missing property</b>: the property is cleared – the method should return {@code null}.</li>
 *   <li><b>Error scenario – security manager blocks access</b>: a custom {@code SecurityManager}
 *       throws {@code SecurityException} on attempts to read the property – the exception must
 *       propagate.</li>
 * </ul>
 *
 * <p>Each test saves the original {@code java.vendor} value in {@link #saveOriginal()}
 * and restores it in {@link #restoreOriginal()} to guarantee isolation.</p>
 */
public class SystemInfoTest {

    private static final String PROP_NAME = "java.vendor";

    /** Holds the original system‑property value so we can put it back after each test. */
    private String originalValue;

    @Before
    public void saveOriginal() {
        originalValue = System.getProperty(PROP_NAME);
    }

    @After
    public void restoreOriginal() {
        // Restore the property to its original state.
        if (originalValue != null) {
            System.setProperty(PROP_NAME, originalValue);
        } else {
            System.clearProperty(PROP_NAME);
        }
        // Remove any custom security manager that may have been installed.
        System.setSecurityManager(null);
    }

    /**
     * Typical use‑case: the {@code java.vendor} system property is set.
     * The method should return the exact value that was set.
     */
    @Test
    public void whenJavaVendorPropertyIsSet_thenGetJavaVendorReturnsIt() {
        System.setProperty(PROP_NAME, "Acme Corp");
        assertEquals("Acme Corp", SystemInfo.getJavaVendor());
    }

    /**
     * Edge case: the {@code java.vendor} property is not defined.
     * According to the contract of {@code OptionHelper.getSystemProperty(..., null)},
     * the method must return {@code null}.
     */
    @Test
    public void whenJavaVendorPropertyIsMissing_thenGetJavaVendorReturnsNull() {
        System.clearProperty(PROP_NAME);
        assertNull(SystemInfo.getJavaVendor());
    }

    /**
     * Error scenario: a {@link SecurityManager} forbids reading the property.
     * The underlying call to {@code System.getProperty} triggers a {@code SecurityException},
     * which should propagate out of {@code SystemInfo#getJavaVendor()}.
     */
    @Test
    public void whenSecurityManagerDeniesAccess_thenGetJavaVendorPropagatesSecurityException() {
        // Install a security manager that throws on attempts to read the specific property.
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(java.security.Permission perm) {
                // Allow everything except the read of "java.vendor".
                if (perm instanceof java.util.PropertyPermission
                        && perm.getName().equals(PROP_NAME)
                        && perm.getActions().contains("read")) {
                    throw new SecurityException("Access denied to " + PROP_NAME);
                }
                // Otherwise allow.
            }
        });

        // Ensure the property exists – the test is about the permission, not the value.
        System.setProperty(PROP_NAME, "ShouldNotBeRead");

        try {
            SystemInfo.getJavaVendor();
            fail("Expected SecurityException to be thrown by the custom SecurityManager");
        } catch (SecurityException e) {
            assertEquals("Access denied to " + PROP_NAME, e.getMessage());
        }
    }
}
