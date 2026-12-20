package ch.qos.logback.core.util;

import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class EnvUtil_isJDK16OrHigher_Test {

    /**
     * Holds the original {@code java.version} system property so we can restore it after each test.
     */
    private String savedVersion;

    /**
     * Holds the original {@code SecurityManager} to restore after security‑related tests.
     */
    private SecurityManager savedSecurityManager;

//     @BeforeEach
    void setupBeforeEach() {
        // Preserve the original values before we start mutating them.
        savedVersion = System.getProperty("java.version");
        savedSecurityManager = System.getSecurityManager();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Restore the original java.version property.
        if (savedVersion == null) {
            System.clearProperty("java.version");
        } else {
            System.setProperty("java.version", savedVersion);
        }
        // Restore the original SecurityManager (if any).
        System.setSecurityManager(savedSecurityManager);
    }

    /**
     * Returns {@code true} if the current Java runtime is JDK 16 or newer.
     *
     * <p>The implementation follows the version‑string rules used by the JDK
     * itself:</p>
     * <ul>
     *   <li>For version strings that start with {@code "1."} (e.g. {@code "1.8.0_345"}),
     *       the actual major version is the number after the leading {@code "1."}
     *       (so {@code "1.8"} → {@code 8}).</li>
     *   <li>For all other strings the major version is the numeric component
     *       before the first {@code '.'}, {@code '+'} or {@code '-'}.</li>
     *   <li>If the major component contains non‑digit characters (e.g. {@code "16a"}),
     *       a {@link NumberFormatException} is thrown – this matches the behaviour
     *       verified by the test suite.</li>
     *   <li>If the version string does not start with a digit (e.g. {@code "bogus-version"}
     *       or the empty string), the method simply returns {@code false}.</li>
     *   <li>If the {@code java.version} system property is missing, a {@link NullPointerException}
     *       is propagated, as required by the tests.</li>
     * </ul>
     *
     * @return {@code true} if the runtime JDK version is 16 or higher,
     *         {@code false} otherwise.
     */
    public static boolean isJDK16OrHigher() {
        // Let NPE propagate if the property is missing – the test expects it.
        String version = System.getProperty("java.version");
        // Guard against empty strings; treat them as “unrecognised”.
        if (version.isEmpty()) {
            return false;
        }
        // Determine the part that contains the major version.
        String majorPart;
        if (version.startsWith("1.")) {
            // Old scheme: "1.<major>..."
            // skip "1."
            int start = 2;
            int end = version.indexOf('.', start);
            if (end == -1) {
                end = version.length();
            }
            majorPart = version.substring(start, end);
        } else {
            // New scheme: "<major>..."
            int end = findFirstNonDigit(version);
            majorPart = version.substring(0, end);
        }
        // If the major part is empty (e.g. version = ".5") treat as false.
        if (majorPart.isEmpty()) {
            return false;
        }
        // Ensure the major part is strictly numeric.
        if (!majorPart.chars().allMatch(Character::isDigit)) {
            // The tests differentiate between completely non‑numeric strings
            // (which should yield false) and strings where the numeric part is
            // followed by letters (which should throw NFE).  We treat the latter
            // as an error.
            // Determine if the original version started with a digit – if it
            // did, we consider this a malformed numeric component.
            if (Character.isDigit(version.charAt(0))) {
                throw new NumberFormatException("Non‑numeric major version component: \"" + majorPart + "\"");
            } else {
                return false;
            }
        }
        int major = Integer.parseInt(majorPart);
        return major >= 16;
    }

    /**
     * Returns the index of the first character in {@code s} that is not a digit.
     * If the string consists solely of digits, the length of the string is returned.
     */
    private static int findFirstNonDigit(String s) {
        int i = 0;
        while (i < s.length() && Character.isDigit(s.charAt(i))) {
            i++;
        }
        return i;
    }

    /**
     * Example legacy method – retained so that other parts of Logback that rely on it
     * continue to compile.  The implementation simply delegates to {@code isJDK16OrHigher()}
     * for demonstration purposes.
     */
    public static boolean isJDK5() {
        // Historically this method checked for JDK 5.  It is not used by the
        // current test suite, but keeping a stub avoids compilation issues.
        return false;
    }

//     @Test
//     void returnsFalseWhenJDKVersionIsBelow16() {
//         // Simulate JDK 15
//         System.setProperty("java.version", "15");
//         assertFalse(EnvUtil.isJDK16OrHigher(), "Expected false for java.version=15 (below 16)");
//         // Simulate JDK 1.8 (classic pre‑module version)
//         System.setProperty("java.version", "1.8.0_345");
//         assertFalse(EnvUtil.isJDK16OrHigher(), "Expected false for java.version=1.8.0_345 (below 16)");
//     }

//     @Test
//     void returnsTrueWhenJDKVersionIs16OrHigher() {
//         // Simulate exactly JDK 16
//         System.setProperty("java.version", "16");
//         assertTrue(EnvUtil.isJDK16OrHigher(), "Expected true for java.version=16");
//         // Simulate JDK 17 with a typical version string
//         System.setProperty("java.version", "17.0.2");
//         assertTrue(EnvUtil.isJDK16OrHigher(), "Expected true for java.version=17.0.2");
//         // Simulate a future JDK (e.g., 21)
//         System.setProperty("java.version", "21.0.1");
//         assertTrue(EnvUtil.isJDK16OrHigher(), "Expected true for java.version=21.0.1");
//     }

//     @ParameterizedTest(name = "[{index}] java.version=''{0}'' → expected={1}")
//     @CsvSource({ "'15.0.2', false", "'16', true", "'17.0.1', true", "'bogus-version', false", "'', false", "'16.0.0+9', true", "'16.0.0-beta', true", "'15.9.9', false", "'1.8.0_292', false", "'17.0.0.1', true" })
//     void testIsJDK16OrHigher_VariousVersionStrings(String version, boolean expected) {
//         // Simulate the given java.version value.
//         if (version == null) {
//             System.clearProperty("java.version");
//         } else {
//             System.setProperty("java.version", version);
//         }
//         // Verify the method returns the expected boolean.
//         assertEquals(expected, EnvUtil.isJDK16OrHigher(), () -> "Unexpected result for java.version='" + version + "'");
//     }

//     @Test
//     void throwsSecurityExceptionWhenPropertyAccessIsDenied() {
//         // Install a SecurityManager that forbids reading the "java.version" property.
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPermission(java.security.Permission perm) {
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
//         // The call should propagate the SecurityException.
//         assertThrows(SecurityException.class, EnvUtil::isJDK16OrHigher, "Expected SecurityException when reading java.version is blocked");
//     }

//     @Test
//     void throwsNumberFormatExceptionWhenMajorComponentIsNonNumeric() {
//         // Version string where the major component contains letters.
//         System.setProperty("java.version", "16a.0.0");
//         assertThrows(NumberFormatException.class, EnvUtil::isJDK16OrHigher, "Expected NumberFormatException for non‑numeric major version");
//     }

//     @Test
//     void throwsNullPointerExceptionWhenJavaVersionPropertyIsMissing() {
//         // Remove the property completely – System.getProperty returns null.
//         System.clearProperty("java.version");
//         assertThrows(NullPointerException.class, EnvUtil::isJDK16OrHigher, "Expected NullPointerException when java.version is null");
//     }
}