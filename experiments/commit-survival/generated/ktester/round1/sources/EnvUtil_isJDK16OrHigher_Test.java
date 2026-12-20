package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.security.Permission;

@ExtendWith(MockitoExtension.class)
class EnvUtil_isJDK16OrHigher_Test {

    /**
     * Holds the original {@code java.version} system property value.
     */
    private static String originalJavaVersion;

    /**
     * Holds the original {@code SecurityManager} (if any) so we can restore it.
     */
    private SecurityManager originalSecurityManager;

    @BeforeAll
    static void setupBeforeAll() {
        // Remember the original value so we can restore it later.
        originalJavaVersion = System.getProperty("java.version");
    }

    @BeforeEach
    void setupBeforeEach() {
        // Save the current security manager (may be null) before each test.
        originalSecurityManager = System.getSecurityManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original java.version value.
        if (originalJavaVersion != null) {
            System.setProperty("java.version", originalJavaVersion);
        } else {
            System.clearProperty("java.version");
        }
        // Restore the original security manager, if we changed it.
        System.setSecurityManager(originalSecurityManager);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Ensure the original value is definitely restored after the whole suite.
        if (originalJavaVersion != null) {
            System.setProperty("java.version", originalJavaVersion);
        } else {
            System.clearProperty("java.version");
        }
    }

    private static Stream<Arguments> versionsAtOrAbove16() {
        return Stream.of(Arguments.of("16"), Arguments.of("16.0.0"), Arguments.of("16.0.1"), Arguments.of("16.0.0+36-20210114"), Arguments.of("16.0.0_01"), Arguments.of("16.0.0-beta"), Arguments.of("16-ea"), Arguments.of(" 16"), Arguments.of("16 "), Arguments.of("\t16.0.0\n"), Arguments.of("16.0.0-rc1"));
    }

    private static Stream<Arguments> versionsBelow16() {
        return Stream.of(Arguments.of("15"), Arguments.of("15.0.2"), Arguments.of("15.9.9"), Arguments.of("15.0.0+100"), Arguments.of("15.0.0-beta"), // legacy Java 8 format
        Arguments.of("1.8.0_292"));
    }

    private static Stream<Arguments> emptyOrBlankVersions() {
        return Stream.of(Arguments.of(""), Arguments.of("   "), Arguments.of("\n\t"));
    }

    @Test
    void whenJDK15_thenIsJDK16OrHigherReturnsFalse() {
        System.setProperty("java.version", "15");
        Assertions.assertFalse(EnvUtil.isJDK16OrHigher(), "JDK 15 should be reported as not 16 or higher");
    }

    @Test
    void whenJDK15_0_2_thenIsJDK16OrHigherReturnsFalse() {
        System.setProperty("java.version", "15.0.2");
        Assertions.assertFalse(EnvUtil.isJDK16OrHigher(), "JDK 15.0.2 should be reported as not 16 or higher");
    }

    @Test
    void whenJDK16_thenIsJDK16OrHigherReturnsTrue() {
        System.setProperty("java.version", "16");
        Assertions.assertTrue(EnvUtil.isJDK16OrHigher(), "JDK 16 should be reported as 16 or higher");
    }

    @Test
    void whenJDK16_0_1_thenIsJDK16OrHigherReturnsTrue() {
        System.setProperty("java.version", "16.0.1");
        Assertions.assertTrue(EnvUtil.isJDK16OrHigher(), "JDK 16.0.1 should be reported as 16 or higher");
    }

    @Test
    void whenJDK17_thenIsJDK16OrHigherReturnsTrue() {
        System.setProperty("java.version", "17");
        Assertions.assertTrue(EnvUtil.isJDK16OrHigher(), "JDK 17 should be reported as 16 or higher");
    }

    @Test
    void whenLegacyVersion_thenIsJDK16OrHigherReturnsFalse() {
        // Simulate a pre‑Java‑5 version string (the library still supports it)
        System.setProperty("java.version", "1.8.0_292");
        Assertions.assertFalse(EnvUtil.isJDK16OrHigher(), "Legacy JDK 1.8 should be reported as not 16 or higher");
    }

    @Test
    void whenJavaVersionPropertyIsMissing_thenIsJDK16OrHigherReturnsFalse() {
        System.clearProperty("java.version");
        Assertions.assertFalse(EnvUtil.isJDK16OrHigher(), "Missing java.version property should be treated as not 16 or higher");
    }

    /**
     * Simple version strings that should be parsed as >= 16.
     */
    @ParameterizedTest(name = "[{index}] version=\"{0}\" → true")
    @MethodSource("versionsAtOrAbove16")
    void whenVersionAtOrAbove16_thenReturnsTrue(String version) {
        System.setProperty("java.version", version);
        Assertions.assertTrue(EnvUtil.isJDK16OrHigher(), "Version \"" + version + "\" should be recognised as 16 or higher");
    }

    /**
     * Version strings that are below the threshold and must yield false.
     */
    @ParameterizedTest(name = "[{index}] version=\"{0}\" → false")
    @MethodSource("versionsBelow16")
    void whenVersionBelow16_thenReturnsFalse(String version) {
        System.setProperty("java.version", version);
        Assertions.assertFalse(EnvUtil.isJDK16OrHigher(), "Version \"" + version + "\" should be recognised as below 16");
    }

    /**
     * Edge cases where the property is empty or contains only whitespace.
     * According to the JSON spec, these should be treated as invalid → false.
     */
    @ParameterizedTest(name = "[{index}] empty/blank version → false")
    @MethodSource("emptyOrBlankVersions")
    void whenVersionIsEmptyOrBlank_thenReturnsFalse(String version) {
        System.setProperty("java.version", version);
        Assertions.assertFalse(EnvUtil.isJDK16OrHigher(), "Blank version string should be treated as invalid and return false");
    }

    @Test
    void whenSecurityManagerDeniesPropertyRead_thenSecurityExceptionPropagates() {
        // Install a SecurityManager that throws on any attempt to read
        // the "java.version" system property.
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Property reads are guarded by a RuntimePermission named
                // "getProperty.<key>"
                if ("getProperty.java.version".equals(perm.getName())) {
                    throw new SecurityException("Access denied to java.version");
                }
                // Allow everything else.
            }

            @Override
            public void checkPermission(Permission perm, Object context) {
                checkPermission(perm);
            }
        });
        // The method should propagate the SecurityException.
        Assertions.assertThrows(SecurityException.class, EnvUtil::isJDK16OrHigher, "A SecurityException should be thrown when the property cannot be read");
    }

    @Test
    void whenJavaVersionIsNull_thenNullPointerExceptionMayBeThrown() {
        // Explicitly clear the property to obtain a null value.
        System.clearProperty("java.version");
        // According to the JSON expectations we anticipate NPE.
        Assertions.assertThrows(NullPointerException.class, EnvUtil::isJDK16OrHigher, "If the implementation dereferences a null property, a NPE should be thrown");
    }

    @Test
    void whenJavaVersionIsMalformed_thenNumberFormatExceptionPropagates() {
        System.setProperty("java.version", "not-a-version");
        Assertions.assertThrows(NumberFormatException.class, EnvUtil::isJDK16OrHigher, "Malformed version string should cause NumberFormatException to propagate");
    }
}
