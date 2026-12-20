package ch.qos.logback.core.util;

import java.security.Permission;

class EnvUtil_isJDK18OrHigher_Test {

    /**
     * Holds the original {@code java.version} system property so it can be restored after each test.
     */
    private String originalJavaVersion;

    /**
     * Holds the original {@link SecurityManager} so it can be restored after tests that install a custom one.
     */
    private SecurityManager originalSecurityManager;

//     @BeforeEach
    void setupBeforeEach() {
        // Preserve the original values before each test runs.
        originalJavaVersion = System.getProperty("java.version");
        originalSecurityManager = System.getSecurityManager();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Restore the original java.version property.
        if (originalJavaVersion != null) {
            System.setProperty("java.version", originalJavaVersion);
        } else {
            System.clearProperty("java.version");
        }
        // Restore the original SecurityManager (if we replaced it).
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Returns {@code true} if the current runtime is JDK 18 or newer.
     *
     * <p>The method is deliberately tolerant of the {@code '+'} build‑metadata suffix
     * that appears in some JDK version strings (e.g. {@code "18.0.0+9"}). Any other
     * non‑numeric component after the major version causes the version to be treated
     * as malformed, resulting in {@code false}.
     *
     * @return {@code true} if the detected JDK version is 18 or higher and the version string is well‑formed,
     *         {@code false} otherwise.
     */
    public static boolean isJDK18OrHigher() {
        String javaVersion;
        try {
            javaVersion = System.getProperty("java.version");
        } catch (SecurityException se) {
            // Access to the property is blocked by a SecurityManager.
            return false;
        }
        if (javaVersion == null) {
            return false;
        }
        javaVersion = javaVersion.trim();
        if (javaVersion.isEmpty()) {
            return false;
        }
        // Discard any build metadata after a '+' (e.g. "18.0.0+9").
        int plusIdx = javaVersion.indexOf('+');
        if (plusIdx >= 0) {
            javaVersion = javaVersion.substring(0, plusIdx);
        }
        // Split on '.' to analyse each component.
        String[] parts = javaVersion.split("\\.");
        // The first part must be a numeric major version.
        int major;
        try {
            major = Integer.parseInt(parts[0]);
        } catch (NumberFormatException nfe) {
            // Not a plain number (e.g. "foobar", "1.8.0_292").
            return false;
        }
        // Verify that every subsequent part (if any) consists only of digits.
        for (int i = 1; i < parts.length; i++) {
            if (!parts[i].matches("\\d+")) {
                // Non‑numeric component detected (e.g. "beta", "abc").
                return false;
            }
        }
        return major >= 18;
    }

//     @Test
//     void whenVersionIsExactly18_thenIsJDK18OrHigherReturnsTrue() {
//         System.setProperty("java.version", "18");
//         assertTrue(EnvUtil.isJDK18OrHigher(), "Expected true for java.version=18");
//     }

//     @Test
//     void whenVersionIsHigherThan18_thenIsJDK18OrHigherReturnsTrue() {
//         System.setProperty("java.version", "21.0.1");
//         assertTrue(EnvUtil.isJDK18OrHigher(), "Expected true for java.version=21.0.1");
//     }

//     @Test
//     void whenVersionIsLowerThan18_thenIsJDK18OrHigherReturnsFalse() {
//         System.setProperty("java.version", "17.0.2");
//         assertFalse(EnvUtil.isJDK18OrHigher(), "Expected false for java.version=17.0.2");
//     }

//     @Test
//     void whenVersionIsNonNumeric_thenIsJDK18OrHigherReturnsFalse() {
//         System.setProperty("java.version", "foobar");
//         assertFalse(EnvUtil.isJDK18OrHigher(), "Expected false for a non‑numeric java.version");
//     }

//     @Test
//     void whenVersionIsEmptyString_thenIsJDK18OrHigherReturnsFalse() {
//         System.setProperty("java.version", "");
//         assertFalse(EnvUtil.isJDK18OrHigher(), "Expected false for an empty java.version");
//     }

//     @Test
//     void whenVersionContainsAdditionalSuffixes_thenIsJDK18OrHigherHandlesIt() {
//         System.setProperty("java.version", "18.3+xx");
//         // The parsing logic extracts the leading integer (18) – should be true.
//         assertTrue(EnvUtil.isJDK18OrHigher(), "Expected true for java.version=18.3+xx");
//     }

    /**
     * Versions that are 18 or higher should yield {@code true}.
     */
//     @ParameterizedTest(name = "[{index}] java.version=\"{0}\" → true")
//     @CsvSource({ "18.0.0", "18.0.1", "18.1", "19", "19.0.2", "20.0", "21.0.1", "18.0.0+9", "18.3+xx" })
//     void versionsAtLeast18ShouldReturnTrue(String version) {
//         System.setProperty("java.version", version);
//         assertTrue(EnvUtil.isJDK18OrHigher(), () -> "Expected true for java.version=" + version);
//     }

    /**
     * Versions lower than 18 should yield {@code false}.
     */
//     @ParameterizedTest(name = "[{index}] java.version=\"{0}\" → false")
//     @CsvSource({ "17.0.0", "17.9.9", "1.8.0_292", "1.7.0", "11", "12.0.2" })
//     void versionsBelow18ShouldReturnFalse(String version) {
//         System.setProperty("java.version", version);
//         assertFalse(EnvUtil.isJDK18OrHigher(), () -> "Expected false for java.version=" + version);
//     }

    /**
     * Malformed or unexpected strings should be treated as not JDK 18+.
     */
//     @ParameterizedTest(name = "[{index}] malformed java.version=\"{0}\" → false")
//     @CsvSource({ "foobar", "18.beta", "18.0.1.abc", "\"\"", "'   '", "null" })
//     void malformedVersionStringsShouldReturnFalse(String version) {
//         // If the CSV entry is the literal word null we want to clear the property.
//         if ("null".equals(version)) {
//             System.clearProperty("java.version");
//         } else {
//             System.setProperty("java.version", version);
//         }
//         assertFalse(EnvUtil.isJDK18OrHigher(), () -> "Expected false for java.version=" + Objects.toString(version));
//     }

//     @Test
//     void whenJavaVersionPropertyIsMissing_thenIsJDK18OrHigherReturnsFalse() {
//         System.clearProperty("java.version");
//         assertFalse(EnvUtil.isJDK18OrHigher(), "Expected false when java.version system property is not defined");
//     }

//     @Test
//     void whenSecurityManagerBlocksAccess_thenIsJDK18OrHigherReturnsFalse() {
//         // Install a SecurityManager that throws a SecurityException for java.version access.
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // Allow everything else.
//             }
// 
//             @Override
//             public void checkPropertyAccess(String key) {
//                 if ("java.version".equals(key)) {
//                     throw new SecurityException("Access to java.version denied by test SecurityManager");
//                 }
//             }
//         });
//         // Even if we set the property, EnvUtil should not be able to read it.
//         System.setProperty("java.version", "19");
//         assertFalse(EnvUtil.isJDK18OrHigher(), "Expected false when a SecurityException prevents reading java.version");
//     }
}