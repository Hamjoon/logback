package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.net.URL;
import java.security.AccessControlException;
import java.security.Permission;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Loader_getClassLoaderAsPrivileged_Test {

    /**
     * Holds the original value of the private static flag so we can restore it after each test.
     */
    private static Boolean originalHasPermission;

    /**
     * Holds the original SecurityManager (if any) so we can restore it after the suite.
     */
    private static SecurityManager originalSecurityManager;

    /**
     * Dummy class used to obtain a known ClassLoader instance.
     */
    private static class Dummy {
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Capture the original flag value once for the whole test suite.
        originalHasPermission = getHasGetClassLoaderPermission();
        // Capture the original SecurityManager (may be null).
        originalSecurityManager = System.getSecurityManager();
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // By default each test starts with the flag cleared; individual tests will set it as needed.
        setHasGetClassLoaderPermission(false);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Ensure the flag is reset after each test to avoid cross‑test contamination.
        setHasGetClassLoaderPermission(false);
        // Reset any custom SecurityManager that a test may have installed.
        System.setSecurityManager(null);
    }

    @AfterAll
    static void teardownAfterAll() throws Exception {
        // Restore the flag to its original state after all tests have run.
        setHasGetClassLoaderPermission(originalHasPermission);
        // Restore the original SecurityManager.
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Helper to set the private static field {@code HAS_GET_CLASS_LOADER_PERMISSION}.
     */
    private static void setHasGetClassLoaderPermission(boolean value) throws Exception {
        Field f = Loader.class.getDeclaredField("HAS_GET_CLASS_LOADER_PERMISSION");
        f.setAccessible(true);
        f.setBoolean(null, value);
    }

    /**
     * Helper to read the current value of the private static field (used for sanity checks).
     */
    private static boolean getHasGetClassLoaderPermission() throws Exception {
        Field f = Loader.class.getDeclaredField("HAS_GET_CLASS_LOADER_PERMISSION");
        f.setAccessible(true);
        return f.getBoolean(null);
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> falseFlagProvider() {
        return Stream.of(Arguments.of(Loader.class, "Loader.class"), Arguments.of(String.class, "String.class"));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> trueFlagProvider() {
        return Stream.of(// Loader class – should return its (non‑null) class loader
        Arguments.of(Loader.class, Loader.class.getClassLoader(), "Loader.class (application/system class loader)"), // java.lang.String – bootstrap class loader, represented as null
        Arguments.of(String.class, null, "String.class (bootstrap class loader)"), // Primitive type – no class loader
        Arguments.of(int.class, null, "int.class (primitive)"), // java.util.ArrayList – typically the system class loader
        Arguments.of(java.util.ArrayList.class, java.util.ArrayList.class.getClassLoader(), "ArrayList.class (system class loader)"), // null argument – we expect a NullPointerException (handled separately)
        Arguments.of(null, NullPointerException.class, "null argument"));
    }

    @Test
    void whenPermissionFlagIsFalse_thenReturnsNull() throws Exception {
        // GIVEN: the permission flag is false (setupBeforeEach already ensures this)
        assertFalse(getHasGetClassLoaderPermission(), "pre‑condition: flag must be false");
        // WHEN
        ClassLoader result = Loader.getClassLoaderAsPrivileged(Dummy.class);
        // THEN
        assertNull(result, "Expected null when HAS_GET_CLASS_LOADER_PERMISSION is false");
    }

    @Test
    void whenPermissionFlagIsTrue_thenReturnsClassLoaderOfClass() throws Exception {
        // GIVEN: enable the permission flag
        setHasGetClassLoaderPermission(true);
        assertTrue(getHasGetClassLoaderPermission(), "pre‑condition: flag must be true");
        // WHEN
        ClassLoader result = Loader.getClassLoaderAsPrivileged(Dummy.class);
        // THEN
        assertNotNull(result, "Expected a non‑null ClassLoader when permission flag is true");
        assertEquals(Dummy.class.getClassLoader(), result, "Returned ClassLoader should be the one belonging to the supplied class");
    }

    @ParameterizedTest(name = "[{index}] flag=false → clazz={1} → expect null")
    @MethodSource("falseFlagProvider")
    void whenFlagFalse_thenAlwaysReturnsNull(Class<?> clazz, String description) throws Exception {
        // GIVEN
        assertFalse(getHasGetClassLoaderPermission(), "pre‑condition: flag must be false for this group");
        // WHEN
        ClassLoader result = Loader.getClassLoaderAsPrivileged(clazz);
        // THEN
        assertNull(result, "Expected null regardless of supplied class when permission flag is false");
    }

    @ParameterizedTest(name = "[{index}] flag=true → clazz={2}")
    @MethodSource("trueFlagProvider")
    void whenFlagTrue_variousInputs(Class<?> clazz, Object expected, String description) throws Exception {
        // GIVEN
        setHasGetClassLoaderPermission(true);
        assertTrue(getHasGetClassLoaderPermission(), "pre‑condition: flag must be true for this group");
        // WHEN / THEN
        if (clazz == null) {
            // Expect NullPointerException when the argument itself is null
            assertThrows(NullPointerException.class, () -> Loader.getClassLoaderAsPrivileged(null), "Expected NullPointerException for null class argument");
        } else {
            ClassLoader result = Loader.getClassLoaderAsPrivileged(clazz);
            if (expected == null) {
                assertNull(result, "Expected null ClassLoader for " + description);
            } else {
                assertNotNull(result, "Expected a non‑null ClassLoader for " + description);
                assertEquals(expected, result, "Returned ClassLoader should match the one of the supplied class for " + description);
            }
        }
    }

    // -----------------------------------------------------------------
    @Test
    void whenSecurityManagerDeniesGetClassLoader_thenThrowsSecurityException() throws Exception {
        // GIVEN: permission flag true
        setHasGetClassLoaderPermission(true);
        assertTrue(getHasGetClassLoaderPermission());
        // Install a SecurityManager that rejects the "getClassLoader" RuntimePermission.
        SecurityManager denyingSM = new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                if (perm instanceof RuntimePermission && "getClassLoader".equals(perm.getName())) {
                    throw new SecurityException("Access to getClassLoader denied by test SecurityManager");
                }
                // Allow everything else
            }
        };
        System.setSecurityManager(denyingSM);
        // WHEN / THEN: the privileged call should propagate the SecurityException
        assertThrows(SecurityException.class, () -> Loader.getClassLoaderAsPrivileged(Loader.class), "Expected a SecurityException when SecurityManager denies getClassLoader permission");
    }
}
