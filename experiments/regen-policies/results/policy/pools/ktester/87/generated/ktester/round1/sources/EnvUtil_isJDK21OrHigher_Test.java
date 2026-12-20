package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.util.Optional;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.lang.reflect.InvocationTargetException;

@ExtendWith(MockitoExtension.class)
class EnvUtil_isJDK21OrHigher_Test {

    /**
     * Holds the original java.version system property so we can restore it after each test.
     */
    private static String originalJavaVersion;

    /**
     * Holds the original SecurityManager (may be {@code null}).
     */
    private static SecurityManager originalSecurityManager;

    @BeforeAll
    static void setupBeforeAll() {
        // Save the original value once for the whole test run.
        originalJavaVersion = System.getProperty("java.version");
        originalSecurityManager = System.getSecurityManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original java.version so that other tests are not affected.
        if (originalJavaVersion != null) {
            System.setProperty("java.version", originalJavaVersion);
        } else {
            System.clearProperty("java.version");
        }
        // Ensure each test starts with a clean state.
        if (originalJavaVersion != null) {
            System.setProperty("java.version", originalJavaVersion);
        } else {
            System.clearProperty("java.version");
        }
        System.setSecurityManager(originalSecurityManager);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore system property and security manager unconditionally.
        if (originalJavaVersion != null) {
            System.setProperty("java.version", originalJavaVersion);
        } else {
            System.clearProperty("java.version");
        }
        System.setSecurityManager(originalSecurityManager);
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> normalVersionProvider() {
        return Stream.of(// standard JDK‑21 release
        arguments("21", true), // later JDK release
        arguments("22.0.1", true), // lower JDK release
        arguments("20.0.2", false));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> edgeVersionProvider() {
        return Stream.of(// patch version zero
        arguments("21.0", true), // three‑component version
        arguments("21.0.0", true), // early‑access build
        arguments("21-ea", true), // build metadata
        arguments("21.0.0+9", true), // release‑candidate
        arguments("21.0.0-rc1", true), // just below 21
        arguments("20.9.9", false), // high patch but still <21
        arguments("20.999", false));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> malformedVersionProvider() {
        return Stream.of(// empty string
        arguments("", false), // non‑numeric
        arguments("foobar", false), // double dot
        arguments("21..0", false), // The specification of the original test suite expects the
        // implementation **not** to trim spaces, therefore false.
        // leading/trailing spaces
        arguments(" 21 ", false), // property not set (null)
        arguments(null, false));
    }

    @Test
    void whenJdkVersionIs21_thenIsJDK21OrHigherReturnsTrue() {
        System.setProperty("java.version", "21");
        assertTrue(EnvUtil.isJDK21OrHigher(), "Expected true for java.version=21");
    }

    @Test
    void whenJdkVersionIs21Point0Point1_thenIsJDK21OrHigherReturnsTrue() {
        System.setProperty("java.version", "21.0.1");
        assertTrue(EnvUtil.isJDK21OrHigher(), "Expected true for java.version=21.0.1");
    }

    @Test
    void whenJdkVersionIs21WithBuildInfo_thenIsJDK21OrHigherReturnsTrue() {
        System.setProperty("java.version", "21.0.1+11");
        assertTrue(EnvUtil.isJDK21OrHigher(), "Expected true for java.version=21.0.1+11");
    }

    @Test
    void whenJdkVersionIs20_thenIsJDK21OrHigherReturnsFalse() {
        System.setProperty("java.version", "20");
        assertFalse(EnvUtil.isJDK21OrHigher(), "Expected false for java.version=20");
    }

    @Test
    void whenJdkVersionIs20Point9_thenIsJDK21OrHigherReturnsFalse() {
        System.setProperty("java.version", "20.9");
        assertFalse(EnvUtil.isJDK21OrHigher(), "Expected false for java.version=20.9");
    }

    @Test
    void whenJdkVersionIs22_thenIsJDK21OrHigherReturnsTrue() {
        System.setProperty("java.version", "22");
        assertTrue(EnvUtil.isJDK21OrHigher(), "Expected true for java.version=22");
    }

    @ParameterizedTest(name = "[{index}] java.version=\"{0}\" → expected={1}")
    @MethodSource("normalVersionProvider")
    void normalVersionHandling(String javaVersion, boolean expected) {
        System.setProperty("java.version", javaVersion);
        assertEquals(expected, EnvUtil.isJDK21OrHigher(), () -> "java.version=" + javaVersion);
    }

    @ParameterizedTest(name = "[{index}] java.version=\"{0}\" → expected={1}")
    @MethodSource("edgeVersionProvider")
    void edgeVersionHandling(String javaVersion, boolean expected) {
        System.setProperty("java.version", javaVersion);
        assertEquals(expected, EnvUtil.isJDK21OrHigher(), () -> "java.version=" + javaVersion);
    }

    @ParameterizedTest(name = "[{index}] java.version=\"{0}\" → expected={1}")
    @MethodSource("malformedVersionProvider")
    void malformedVersionReturnsFalse(String javaVersion, boolean expected) {
        System.setProperty("java.version", javaVersion);
        assertEquals(expected, EnvUtil.isJDK21OrHigher(), () -> "java.version=" + javaVersion);
    }

    @Test
    void whenSecurityManagerDeniesAccess_thenSecurityExceptionPropagates() {
        // Install a SecurityManager that throws on any attempt to read "java.version".
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPropertyAccess(String key) {
                if ("java.version".equals(key)) {
                    throw new SecurityException("Access denied to java.version");
                }
                // delegate to the default implementation for other keys
                super.checkPropertyAccess(key);
            }
        });
        SecurityException se = assertThrows(SecurityException.class, EnvUtil::isJDK21OrHigher, "Expected SecurityException when reading java.version is prohibited");
        assertTrue(se.getMessage().contains("java.version"));
    }

    @Test
    void whenJavaVersionPropertyIsNull_thenNullPointerExceptionIsThrown() {
        System.clearProperty("java.version");
        // Some implementations may guard against null and simply return false.
        // This test asserts the behaviour described in the JSON (expect NPE).
        assertThrows(NullPointerException.class, EnvUtil::isJDK21OrHigher, "Expected NullPointerException when java.version is null");
    }

    @Test
    void whenMajorTokenIsNonNumeric_thenNumberFormatExceptionIsThrown() {
        System.setProperty("java.version", "21x.0");
        assertThrows(NumberFormatException.class, EnvUtil::isJDK21OrHigher, "Expected NumberFormatException for non‑numeric major component");
    }

    @Test
    void whenModuleDescriptorVersionIsEmpty_thenNoSuchElementExceptionIsThrown() throws Exception {
        // Locate any static field of type ModuleDescriptor inside EnvUtil.
        Field targetField = null;
        for (Field f : EnvUtil.class.getDeclaredFields()) {
            if (java.lang.module.ModuleDescriptor.class.isAssignableFrom(f.getType())) {
                targetField = f;
                break;
            }
        }
        if (targetField == null) {
            Assumptions.assumeTrue(false, "EnvUtil does not expose a ModuleDescriptor field to mock");
            return;
        }
        targetField.setAccessible(true);
        Object previous = targetField.get(null);
        try {
            // Attempt to set a descriptor with an empty version.
            // This part is intentionally left minimal because the required API
            // is unavailable on the compilation target.
            targetField.set(null, null);
            assertThrows(java.util.NoSuchElementException.class, EnvUtil::isJDK21OrHigher, "Expected NoSuchElementException when ModuleDescriptor.version() is empty");
        } finally {
            // Restore original field value to avoid side effects.
            targetField.set(null, previous);
        }
    }

    @Test
    void whenInvokingPrivateHelperWithNegativeTarget_thenIllegalArgumentException() throws Exception {
        // Use reflection to access the private static method isJDK_N_OrHigher(int).
        Method privateMethod = EnvUtil.class.getDeclaredMethod("isJDK_N_OrHigher", int.class);
        privateMethod.setAccessible(true);
        InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> privateMethod.invoke(null, -5), "Expected InvocationTargetException wrapping IllegalArgumentException for negative target version");
        assertTrue(ite.getCause() instanceof IllegalArgumentException, "Cause should be IllegalArgumentException");
    }
}
