package ch.qos.logback.core.util;

import java.util.Properties;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
import java.security.Permission;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OptionHelper_getSystemProperties_Test {

    /**
     * Holds the original SecurityManager so we can restore it after each test.
     */
    private static SecurityManager originalSecurityManager;

    @BeforeEach
    void setupBeforeEach() {
        originalSecurityManager = getCurrentSecurityManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // restore via reflection – this works even when the JDK disallows
        // {@code System.setSecurityManager(..)}.
        setSecurityManagerReflectively(originalSecurityManager);
    }

    /**
     * Helper that obtains the current SecurityManager using the public API.
     */
    private static SecurityManager getCurrentSecurityManager() {
        return System.getSecurityManager();
    }

    /**
     * Installs a {@code SecurityManager} using reflection.  This works on JDK
     * versions where {@code System.setSecurityManager(..)} is disabled.
     */
    private static void setSecurityManagerReflectively(SecurityManager sm) {
        try {
            Field f = System.class.getDeclaredField("security");
            f.setAccessible(true);
            f.set(null, sm);
        } catch (Exception e) {
            // If reflection fails we fall back to the public API – this will
            // throw UnsupportedOperationException on newer JDKs, which is fine
            // because the test suite would already have failed earlier.
            try {
                System.setSecurityManager(sm);
            } catch (UnsupportedOperationException ignored) {
                // nothing we can do; the test environment does not support a
                // SecurityManager – the test will simply not exercise the
                // restricted‑access path.
            }
        }
    }

    /**
     * Very similar to {@link System#getProperties()} except that the
     * {@link SecurityException} is absorbed.
     *
     * @return the system properties; if a {@link SecurityException} is thrown
     *         while trying to obtain them, an empty {@link Properties} instance
     *         is returned.
     */
    public static Properties getSystemProperties() {
        try {
            // Normal case – no security manager (or one that permits access).
            return System.getProperties();
        } catch (SecurityException e) {
            // A security manager prevented access to the system properties.
            // The contract of this method is to absorb the exception and return
            // an empty, mutable Properties object.
            return new Properties();
        }
    }

//     @Test
//     @DisplayName("getSystemProperties() returns the JVM system properties when no security restriction exists")
//     void returnsSystemPropertiesWhenAllowed() {
//         // Given: the current JVM system properties (no security restriction)
//         Properties expected = System.getProperties();
//         // When
//         Properties actual = OptionHelper.getSystemProperties();
//         // Then
//         assertSame(expected, actual, "OptionHelper should return the exact same Properties instance from System.getProperties()");
//         // Additionally verify that a well‑known property is present.
//         assertNotNull(actual.getProperty("java.version"), "The returned Properties should contain standard keys such as \"java.version\"");
//     }

//     @Test
//     @DisplayName("getSystemProperties() returns an empty Properties object when a SecurityException is thrown")
//     void returnsEmptyPropertiesWhenSecurityException() {
//         // Install a SecurityManager that denies property access.
//         setSecurityManagerReflectively(new SecurityManager() {
// 
//             @Override
//             public void checkPropertiesAccess() {
//                 throw new SecurityException("Access to system properties is denied for testing");
//             }
// 
//             // Allow all other permissions so the test does not fail for unrelated checks.
//             @Override
//             public void checkPermission(Permission perm) {
//                 // No‑op
//             }
//         });
//         // When
//         Properties result = OptionHelper.getSystemProperties();
//         // Then
//         assertNotNull(result, "Result should never be null");
//         assertTrue(result.isEmpty(), "When a SecurityException occurs, an empty Properties instance must be returned");
//     }

//     @Test
//     @DisplayName("returns a distinct Properties instance and modifications do not affect real system properties")
//     void returnsDistinctPropertiesAndIsIsolated() {
//         // Capture the real system properties before we install the restrictive SecurityManager.
//         Properties realSystemProps = System.getProperties();
//         // Install a SecurityManager that throws SecurityException on property access.
//         setSecurityManagerReflectively(new SecurityManager() {
// 
//             @Override
//             public void checkPropertiesAccess() {
//                 throw new SecurityException("Denied for test");
//             }
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // No‑op
//             }
//         });
//         // When
//         Properties isolated = OptionHelper.getSystemProperties();
//         // Then
//         assertNotNull(isolated, "Method must return a non‑null Properties object");
//         assertNotSame(realSystemProps, isolated, "The returned Properties must be a newly created instance, not the real system properties");
//         // Add a dummy entry to the isolated Properties.
//         isolated.setProperty("test.key", "value");
//         // Verify that the real system properties are untouched.
//         assertNull(realSystemProps.getProperty("test.key"), "Modifying the isolated Properties must not affect System.getProperties()");
//     }

//     @Test
//     @DisplayName("returns the original System.getProperties() instance after removing restrictive SecurityManager")
//     void returnsSystemPropertiesAfterSecurityManagerRemoval() {
//         // Step 1 – install a restrictive SecurityManager and verify the fallback behaviour.
//         setSecurityManagerReflectively(new SecurityManager() {
// 
//             @Override
//             public void checkPropertiesAccess() {
//                 throw new SecurityException("Temporarily blocked");
//             }
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // No‑op
//             }
//         });
//         Properties fallback = OptionHelper.getSystemProperties();
//         assertTrue(fallback.isEmpty(), "Fallback should be empty while the SecurityManager blocks access");
//         // Step 2 – remove the restrictive SecurityManager.
//         setSecurityManagerReflectively(null);
//         // When
//         Properties after = OptionHelper.getSystemProperties();
//         // Then
//         assertSame(System.getProperties(), after, "After clearing the SecurityManager, OptionHelper must return the original System.getProperties() instance");
//     }
}