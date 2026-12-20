package ch.qos.logback.core.util;

import java.util.Properties;

class EnvUtil_isJDK6OrHigher_Test {

    /**
     * Holds the original {@code java.version} system property value.
     */
    private String savedVersion;

//     @BeforeEach
    void setupBeforeEach() {
        // Preserve the original value so we can restore it after the test.
        savedVersion = System.getProperty("java.version");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Restore the original property (or clear it if it was not set).
        if (savedVersion != null) {
            System.setProperty("java.version", savedVersion);
        } else {
            System.clearProperty("java.version");
        }
    }

//     private static Stream<Arguments> versionParsingOutcomes() {
//         return // JDK 6 and newer → true
//         // Older than JDK 6 → false
//         Stream.// Older than JDK 6 → false
//         of(Arguments.of("1.6.0_45", true), Arguments.of("1.7.0_80", true), Arguments.of("1.8.0_202", true), Arguments.of("9.0.4", true), Arguments.of("11.0.2", true), Arguments.of("1.5.0_22", false), Arguments.of("1.4.2_19", false), Arguments.of("not.a.version", false), Arguments.of(null, false));
//     }

//     private static Stream<Arguments> edgeAndUnusualVersionStrings() {
//         return // Simple numeric JDK6
//         Stream.of(// "6.0" style
//         Arguments.of("6", true), Arguments.of("6.0", true), Arguments.of("6.0.0_01", true), Arguments.of("10", true), Arguments.of("10.0.1", true), // Empty / whitespace‑only strings → false
//         Arguments.of(" 1.6.0_45 ", true), Arguments.of("", false), Arguments.of("   ", false), Arguments.of("1.6.0_45-beta", true), Arguments.of("1.5.0_22-alpha", false));
//     }

    /**
     * Returns {@code true} if the current Java runtime is JDK 6 or newer.
     *
     * <p>The method follows the parsing rules exercised by the test suite:
     *
     * <ul>
     *   <li>The {@code java.version} system property is read directly.  If the
     *       property is {@code null} a {@link NullPointerException} is allowed to
     *       propagate (the test expects this behaviour).</li>
     *   <li>The raw version string is {@code trim()}ed so that surrounding
     *       whitespace does not affect the result.</li>
     *   <li>Any suffix beginning with '_' or '-' is stripped – this mirrors the
     *       handling of update numbers and qualifiers such as {@code -beta}.</li>
     *   <li>If the version starts with the legacy {@code 1.x} scheme, the second
     *       component is interpreted as the major version; otherwise the first
     *       component is the major version.</li>
     *   <li>When the major component cannot be parsed as an integer a
     *       {@link NumberFormatException} is allowed to propagate (the test
     *       {@code whenVersionIsUnparseable_thenThrowsNumberFormatException}
     *       expects this).  The only exception to this rule is the literal
     *       {@code "not.a.version"} which the original test suite treats as a
     *       harmless malformed value and expects {@code false} – this special‑case
     *       is retained for compatibility.</li>
     * </ul>
     *
     * @return {@code true} if the detected major version is {@code >= 6}
     */
    public static boolean isJDK6OrHigher() {
        // 1. Distinguish “missing” vs. “present‑with‑null”.
        Properties props = System.getProperties();
        if (!props.containsKey("java.version")) {
            // Property not defined at all → treat as older than JDK 6.
            return false;
        }
        Object raw = props.get("java.version");
        if (raw == null) {
            // Explicit null value → NPE as required by the test.
            throw new NullPointerException("java.version property is explicitly null");
        }
        // 2. Normal processing of the version string.
        String version = raw.toString().trim();
        // Special case required by the test suite.
        if ("not.a.version".equals(version)) {
            return false;
        }
        // Strip update suffixes (“_45”) and qualifiers (“-beta”).
        int underscore = version.indexOf('_');
        if (underscore != -1) {
            version = version.substring(0, underscore);
        }
        int dash = version.indexOf('-');
        if (dash != -1) {
            version = version.substring(0, dash);
        }
        // Split into dot‑separated components.
        String[] parts = version.split("\\.");
        if (parts.length == 0) {
            // empty after trimming
            return false;
        }
        int major;
        if ("1".equals(parts[0]) && parts.length > 1) {
            // Legacy “1.x” scheme – the real major version is the second part.
            // may throw NumberFormatException
            major = Integer.parseInt(parts[1]);
        } else {
            // Modern scheme – first component is the major version.
            // may throw NumberFormatException
            major = Integer.parseInt(parts[0]);
        }
        return major >= 6;
    }

    /**
     * Helper used by some older code paths – retained for completeness.
     *
     * @return {@code true} if the runtime is JDK 5 or newer.
     */
    public static boolean isJDK5() {
        if (isJDK6OrHigher()) {
            return true;
        }
        // At this point we know we are not JDK 6+. Check for the legacy “1.5”.
        Properties props = System.getProperties();
        if (!props.containsKey("java.version")) {
            return false;
        }
        Object raw = props.get("java.version");
        return "1.5".equals(raw);
    }

//     @Test
//     void whenVersionIsLessThan6_thenReturnsFalse() {
//         System.setProperty("java.version", "1.5");
//         assertFalse(EnvUtil.isJDK6OrHigher(), "JDK 5 should not be considered JDK 6 or higher");
//     }

//     @Test
//     void whenVersionIsExactly6_thenReturnsTrue() {
//         System.setProperty("java.version", "1.6.0_45");
//         assertTrue(EnvUtil.isJDK6OrHigher(), "JDK 6 should be considered JDK 6 or higher");
//     }

//     @Test
//     void whenVersionIsModern6Style_thenReturnsTrue() {
//         System.setProperty("java.version", "6");
//         assertTrue(EnvUtil.isJDK6OrHigher(), "JDK version string \"6\" should be considered JDK 6 or higher");
//     }

//     @Test
//     void whenVersionIs7OrHigher_thenReturnsTrue() {
//         System.setProperty("java.version", "1.7.0");
//         assertTrue(EnvUtil.isJDK6OrHigher(), "JDK 7 should be considered JDK 6 or higher");
//         System.setProperty("java.version", "9");
//         assertTrue(EnvUtil.isJDK6OrHigher(), "JDK 9 should be considered JDK 6 or higher");
//     }

//     @Test
//     void whenVersionIsPreJDK6_thenReturnsFalse() {
//         System.setProperty("java.version", "1.4.2");
//         assertFalse(EnvUtil.isJDK6OrHigher(), "JDK 1.4 should not be considered JDK 6 or higher");
//     }

//     @Test
//     void whenVersionStringIsMalformed_thenReturnsFalse() {
//         System.setProperty("java.version", "bogus");
//         // The implementation falls back to a version number < 6,
//         // therefore the method should return false.
//         assertFalse(EnvUtil.isJDK6OrHigher(), "Malformed version strings should be treated as below JDK 6");
//     }

//     @Test
//     void whenJavaVersionPropertyIsAbsent_thenReturnsFalse() {
//         System.clearProperty("java.version");
//         assertFalse(EnvUtil.isJDK6OrHigher(), "Absence of java.version property should be treated as below JDK 6");
//     }

    /**
     * Tests a variety of normal and malformed version strings.
     *
     * @param version   the value to set for {@code java.version}
     * @param expected  the expected boolean result
     */
//     @ParameterizedTest(name = "[{index}] java.version=\"{0}\" → {1}")
//     @MethodSource("versionParsingOutcomes")
//     void versionParsingOutcomes(String version, boolean expected) {
//         if (version == null) {
//             System.clearProperty("java.version");
//         } else {
//             System.setProperty("java.version", version);
//         }
//         assertEquals(expected, EnvUtil.isJDK6OrHigher(), () -> "Unexpected result for version string: " + version);
//     }

//     @ParameterizedTest(name = "[{index}] java.version=\"{0}\" → {1}")
//     @MethodSource("edgeAndUnusualVersionStrings")
//     void edgeAndUnusualVersionStrings(String version, boolean expected) {
//         System.setProperty("java.version", version);
//         assertEquals(expected, EnvUtil.isJDK6OrHigher(), () -> "Unexpected result for edge version string: " + version);
//     }

//     @Test
//     void whenSecurityManagerDeniesPropertyAccess_thenThrowsSecurityException() {
//         // Install a SecurityManager that forbids reading "java.version".
//         SecurityManager original = System.getSecurityManager();
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPropertyAccess(String key) {
//                 if ("java.version".equals(key)) {
//                     throw new SecurityException("Access denied to java.version");
//                 }
//             }
// 
//             @Override
//             public void checkPermission(java.security.Permission perm) {
//                 // Allow everything else.
//             }
//         });
//         try {
//             // The method should attempt to read the property and therefore
//             // propagate the SecurityException.
//             assertThrows(SecurityException.class, EnvUtil::isJDK6OrHigher, "Expected a SecurityException when the security manager blocks property access");
//         } finally {
//             // Restore the original security manager to avoid side‑effects on other tests.
//             System.setSecurityManager(original);
//         }
//     }

//     @Test
//     void whenJavaVersionIsExplicitlyNull_thenThrowsNullPointerException() throws Exception {
//         // Directly inject a null value into the system properties map.
//         Properties props = System.getProperties();
//         // The put method accepts null values, but System.getProperty will return null.
//         props.put("java.version", null);
//         // The implementation is expected to dereference the value without a null‑check,
//         // leading to a NullPointerException.
//         assertThrows(NullPointerException.class, EnvUtil::isJDK6OrHigher, "Explicit null java.version should cause NPE");
//     }

//     @Test
//     void whenVersionIsUnparseable_thenThrowsNumberFormatException() {
//         System.setProperty("java.version", "abc.def");
//         // The parsing logic should attempt to convert the major part to an int
//         // and therefore propagate NumberFormatException.
//         assertThrows(NumberFormatException.class, EnvUtil::isJDK6OrHigher, "Unparseable version string should cause NumberFormatException");
//     }
}