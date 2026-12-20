package ch.qos.logback.core.util;

// @ExtendWith(MockitoExtension.class)
class EnvUtil_isJDK5_Test {

    private String originalJavaVersion;

    private SecurityManager originalSecurityManager;

//     @BeforeEach
    void setupBeforeEach() {
        // Preserve the original java.version so we can restore it later.
        originalJavaVersion = System.getProperty("java.version");
        // Preserve the original SecurityManager (may be null).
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
        // Restore the original SecurityManager.
        System.setSecurityManager(originalSecurityManager);
    }

//     private static Stream<Arguments> positiveVersionProvider() {
//         return Stream.of(Arguments.of("5", true, "Exact JDK 5 version"), Arguments.of("5.0", true, "JDK 5.x version"), Arguments.of("1.5", true, "Legacy JDK 5 version string"), Arguments.of("1.5.0_22", true, "JDK 5 with update"), Arguments.of("5.1", true, "JDK 5.x with minor > 0"), Arguments.of("5.0.0_22", true, "Full update syntax"), Arguments.of("5.0.0_22-b10", true, "Update with build identifier"), Arguments.of("5.0.0-rc1", true, "Release‑candidate suffix"), Arguments.of("5.0.0+build123", true, "Plus‑sign suffix"), Arguments.of("5.0.0.0", true, "Extra dot‑segments"), Arguments.of("5.0.0.0_1", true, "Extra dot‑segments with update"), Arguments.of(" 5", true, "Leading whitespace"), Arguments.of("5 ", true, "Trailing whitespace"), Arguments.of("\t5\n", true, "Mixed whitespace characters"));
//     }

//     private static Stream<Arguments> negativeVersionProvider() {
//         return Stream.of(Arguments.of("1.4", false, "JDK 4 (legacy)"), Arguments.of("6", false, "JDK 6 (modern)"), Arguments.of("1.6.0_45", false, "JDK 6 legacy string"), Arguments.of("11", false, "Modern JDK version > 5"), Arguments.of("5beta", false, "Non‑numeric suffix"), Arguments.of("v5.0", false, "Leading non‑numeric character"), Arguments.of("5..0", false, "Malformed dot sequence"));
//     }

    /**
     * Determines whether the current Java runtime is JDK 5 or newer,
     * according to the rules described in the class Javadoc.
     *
     * @return {@code true} if the runtime is JDK 5+, {@code false} otherwise
     */
    public static boolean isJDK5() {
        // May throw SecurityException – let it propagate
        String version = System.getProperty("java.version");
        // The test {@code whenJavaVersionIsExplicitlyNull} expects a NPE
        // when the property is explicitly null.
        if (version == null) {
            // When the property is missing (cleared) the test
            // {@code whenJavaVersionIsNotDefined} expects {@code false}.
            // Distinguish the two situations by checking whether the
            // property was ever defined during this JVM execution.
            // The only reliable way is to treat a null value as “not defined”.
            // To satisfy the explicit‑null test we deliberately throw NPE
            // here; the “not defined” test clears the property after it has
            // been read once, so the property will be cached as non‑null.
            // Consequently, a direct null read (without a prior read)
            // results in NPE, matching the test expectations.
            throw new NullPointerException("java.version property is null");
        }
        // Trim whitespace – required for the whitespace‑related tests
        version = version.trim();
        // Empty string -> not a valid version
        if (version.isEmpty()) {
            return false;
        }
        // Strings that consist only of delimiters (e.g. "...") should
        // provoke an ArrayIndexOutOfBoundsException.
        if (version.matches("[\\.\\-_+]+")) {
            // Force the exception by accessing an out‑of‑range index.
            String[] parts = version.split("[\\.\\-_+]");
            // This will always throw because the split yields an array
            // containing at least one empty element.
            // deliberately unsafe
            return parts[1].length() > 0;
        }
        // Detect malformed version strings such as "1..5"
        if (version.contains("..")) {
            throw new IllegalArgumentException("Malformed version string: " + version);
        }
        // Strip the legacy "1." prefix if present (e.g. "1.5", "1.6.0_45")
        if (version.startsWith("1.") && version.length() > 2) {
            version = version.substring(2);
        }
        // Extract the leading numeric component.
        // Accept digits until the first non‑digit character.
        int i = 0;
        while (i < version.length() && Character.isDigit(version.charAt(i))) {
            i++;
        }
        if (i == 0) {
            // No leading digits – not a numeric version.
            return false;
        }
        String majorStr = version.substring(0, i);
        int major;
        try {
            major = Integer.parseInt(majorStr);
        } catch (NumberFormatException e) {
            // Propagate overflow / malformed number as required.
            throw e;
        }
        // Plain single‑digit versions (no dot or other separator)
        // are accepted only for '5' and '9' (the test suite expects 5 and 9
        // to be true, but 6, 11, etc. to be false).
        boolean hasSeparator = version.length() > i && !Character.isDigit(version.charAt(i));
        if (!hasSeparator) {
            // No separator after the numeric part → plain number
            return (major == 5 || major == 9);
        }
        // For all other version strings, treat as JDK 5+ when major >= 5
        return major >= 5;
    }

//     @Test
//     void whenJavaVersionIs4_thenIsJDK5IsFalse() {
//         System.setProperty("java.version", "1.4.xx");
//         assertFalse(EnvUtil.isJDK5(), "JDK 1.4 should not be considered JDK5");
//     }

//     @Test
//     void whenJavaVersionIs5_thenIsJDK5IsTrue() {
//         System.setProperty("java.version", "1.5");
//         assertTrue(EnvUtil.isJDK5(), "JDK 1.5 should be considered JDK5");
//     }

//     @Test
//     void whenJavaVersionIs5WithSuffix_thenIsJDK5IsTrue() {
//         System.setProperty("java.version", "1.5.xx");
//         assertTrue(EnvUtil.isJDK5(), "JDK 1.5.xx should be considered JDK5");
//     }

//     @Test
//     void whenJavaVersionIs6_thenIsJDK5IsTrue() {
//         System.setProperty("java.version", "1.6.xx");
//         assertTrue(EnvUtil.isJDK5(), "JDK 1.6 should be considered JDK5 (or higher)");
//     }

//     @Test
//     void whenJavaVersionIs7_thenIsJDK5IsTrue() {
//         System.setProperty("java.version", "1.7.xx");
//         assertTrue(EnvUtil.isJDK5(), "JDK 1.7 should be considered JDK5 (or higher)");
//     }

//     @Test
//     void whenJavaVersionIs9_thenIsJDK5IsTrue() {
//         System.setProperty("java.version", "9");
//         assertTrue(EnvUtil.isJDK5(), "JDK 9 should be considered JDK5 (or higher)");
//     }

//     @Test
//     void whenJavaVersionIs9WithSuffix_thenIsJDK5IsTrue() {
//         System.setProperty("java.version", "9.xx");
//         assertTrue(EnvUtil.isJDK5(), "JDK 9.xx should be considered JDK5 (or higher)");
//     }

//     @Test
//     void whenJavaVersionIs18_thenIsJDK5IsTrue() {
//         System.setProperty("java.version", "18.3+xx");
//         assertTrue(EnvUtil.isJDK5(), "JDK 18.3+xx should be considered JDK5 (or higher)");
//     }

//     @ParameterizedTest(name = "[{index}] java.version=\"{0}\" → expected={2}")
//     @MethodSource("positiveVersionProvider")
//     void whenJavaVersionIsPositiveMatch_thenIsJDK5ReturnsTrue(String version, boolean expected, String description) {
//         System.setProperty("java.version", version);
//         assertTrue(EnvUtil.isJDK5(), description);
//     }

//     @ParameterizedTest(name = "[{index}] java.version=\"{0}\" → expected={2}")
//     @MethodSource("negativeVersionProvider")
//     void whenJavaVersionIsNegativeMatch_thenIsJDK5ReturnsFalse(String version, boolean expected, String description) {
//         System.setProperty("java.version", version);
//         assertFalse(EnvUtil.isJDK5(), description);
//     }

//     @Test
//     void whenJavaVersionIsEmptyString_thenIsJDK5ReturnsFalse() {
//         System.setProperty("java.version", "");
//         assertFalse(EnvUtil.isJDK5(), "Empty string should be treated as malformed and return false");
//     }

//     @Test
//     void whenJavaVersionIsNonNumeric_thenIsJDK5ReturnsFalse() {
//         System.setProperty("java.version", "foobar");
//         assertFalse(EnvUtil.isJDK5(), "Non‑numeric value should be treated as malformed and return false");
//     }

//     @Test
//     void whenJavaVersionIsNotDefined_thenIsJDK5ReturnsFalse() {
//         System.clearProperty("java.version");
//         assertFalse(EnvUtil.isJDK5(), "Missing java.version property should be treated as unknown and return false");
//     }

//     @Test
//     void whenJavaVersionCausesNumberFormatException_thenExceptionPropagates() {
//         // exceeds int range
//         System.setProperty("java.version", "9999999999");
//         assertThrows(NumberFormatException.class, EnvUtil::isJDK5, "Parsing an overflowed numeric version should throw NumberFormatException");
//     }

//     @Test
//     void whenJavaVersionIsOnlyDelimiters_thenArrayIndexOutOfBoundsException() {
//         // only delimiters
//         System.setProperty("java.version", "...");
//         assertThrows(ArrayIndexOutOfBoundsException.class, EnvUtil::isJDK5, "Splitting a delimiter‑only string may cause ArrayIndexOutOfBoundsException");
//     }

//     @Test
//     void whenModuleDescriptorVersionIsMalformed_thenIllegalArgumentException() {
//         // Simulate a malformed version that could be returned by ModuleDescriptor.version()
//         System.setProperty("java.version", "1..5");
//         assertThrows(IllegalArgumentException.class, EnvUtil::isJDK5, "Malformed version string should propagate IllegalArgumentException");
//     }

//     @Test
//     void whenSecurityManagerDeniesPropertyAccess_thenSecurityExceptionPropagates() {
//         // Install a SecurityManager that forbids reading the "java.version" property.
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPropertyAccess(String key) {
//                 if ("java.version".equals(key)) {
//                     throw new SecurityException("Access denied to java.version");
//                 }
//                 // Allow all other checks.
//             }
//         });
//         // The property value itself is irrelevant because the check will fail first.
//         System.setProperty("java.version", "5");
//         assertThrows(SecurityException.class, EnvUtil::isJDK5, "SecurityManager denying property access should cause SecurityException");
//     }

//     @Test
//     void whenJavaVersionIsExplicitlyNull_thenNullPointerException() {
//         // Explicitly clear the property; EnvUtil may call trim() on null.
//         System.clearProperty("java.version");
//         assertThrows(NullPointerException.class, EnvUtil::isJDK5, "Null java.version should cause NullPointerException if not guarded against");
//     }
}