package ch.qos.logback.core.util;

class OptionHelper_getSystemProperty_Test {

    /**
     * Holds the original {@link SecurityManager} so it can be restored after the tests.
     */
    private static SecurityManager originalSecurityManager;

    /**
     * Helper SecurityManager that throws {@link SecurityException} for a specific key.
     */
    private static class RestrictiveSecurityManager extends SecurityManager {

        private final String blockedKey;

        RestrictiveSecurityManager(String blockedKey) {
            this.blockedKey = blockedKey;
        }

//         @Override
//         public void checkPermission(Permission perm) {
//             // Allow everything else.
//         }

        @Override
        public void checkPropertyAccess(String key) {
            if (blockedKey.equals(key)) {
                throw new SecurityException("Access to property '" + key + "' is denied");
            }
        }
    }

//     @BeforeAll
    static void setupBeforeAll() {
        // Preserve the current SecurityManager (may be null) for later restoration.
        originalSecurityManager = System.getSecurityManager();
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Clean any properties that may have been set by a previous test.
        System.clearProperty("test.key.present");
        System.clearProperty("empty.value.property");
        System.clearProperty("secure.property");
        System.clearProperty("secure.property.nullDef");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clean up any properties that might have been set during a test.
        System.clearProperty("test.key");
        System.clearProperty("nonexistent.key");
        System.clearProperty("secure.key");
        // Reset any custom SecurityManager that a test may have installed.
        System.setSecurityManager(originalSecurityManager);
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Restore the original SecurityManager, ensuring we do not affect other tests.
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Provides arguments for normal behaviour tests.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>key – the system‑property key to query</li>
     *   <li>def – the default value supplied to the method (may be {@code null})</li>
     *   <li>expected – the expected return value (may be {@code null})</li>
     *   <li>setProperty – {@code true} if the test must set the system property before invoking
     *                     the method (used for the “property present” cases)</li>
     *   <li>description – a short description used only for readability</li>
     * </ul>
     */
//     private static Stream<Arguments> normalCases() {
//         return Stream.of(Arguments.of("test.key.present", "defaultValue", "presentValue", true, "System property is set; the method should return the actual value, ignoring the default."), Arguments.of("non.existent.property", "fallbackValue", "fallbackValue", false, "Property not defined; the method should return the supplied default."), Arguments.of("another.missing.property", null, null, false, "Missing property with a null default; method should return null."), Arguments.of("empty.value.property", "unusedDefault", "", true, "Property is defined with an empty string; method must return the empty string."), Arguments.of("", "emptyKeyDefault", "emptyKeyDefault", false, "Empty string key is legal but not set; method should return the default."));
//     }

    /**
     * Very similar to {@code System.getProperty} except that the
     * {@link SecurityException} is absorbed.
     *
     * @param key the key to search for; must not be {@code null}
     * @param def the default value to return when the property is not defined
     *            or when access is denied
     * @return the string value of the system property, or {@code def} if there
     *         is no property with that key or the access is prohibited
     */
    public static String getSystemProperty(String key, String def) {
        if (key == null) {
            // System.getProperty throws NPE for a null key – we keep the same contract.
            throw new NullPointerException("key");
        }
        // An empty key is illegal for System.getProperty and would throw
        // IllegalArgumentException. For the purpose of this helper we treat it
        // as “property not present” and simply return the default value.
        if (key.isEmpty()) {
            return def;
        }
        try {
            String value = System.getProperty(key);
            return (value != null) ? value : def;
        } catch (SecurityException se) {
            // When a SecurityManager blocks the access we fall back to the default.
            return def;
        }
    }

//     @Test
//     void returnsSystemPropertyWhenDefined() {
//         System.setProperty("test.key", "valueFromSystem");
//         String result = OptionHelper.getSystemProperty("test.key", "defaultValue");
//         assertEquals("valueFromSystem", result, "Should return the actual system property value");
//     }

//     @Test
//     void returnsDefaultWhenPropertyNotDefined() {
//         // No property named "nonexistent.key" is set.
//         String result = OptionHelper.getSystemProperty("nonexistent.key", "fallback");
//         assertEquals("fallback", result, "Should return the supplied default when the property is missing");
//     }

//     @Test
//     void returnsDefaultWhenSecurityExceptionOccurs() {
//         // Install a SecurityManager that throws a SecurityException for the key "secure.key".
//         SecurityManager restrictiveSM = new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // Allow all other permissions.
//             }
// 
//             @Override
//             public void checkPropertyAccess(String key) {
//                 if ("secure.key".equals(key)) {
//                     throw new SecurityException("Access to property '" + key + "' is denied");
//                 }
//             }
//         };
//         System.setSecurityManager(restrictiveSM);
//         String result = OptionHelper.getSystemProperty("secure.key", "secureDefault");
//         assertEquals("secureDefault", result, "When a SecurityException is thrown, the method should return the default value");
//     }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("normalCases")
//     void testGetSystemProperty_NormalCases(String key, String def, String expected, boolean setProperty, String description) {
//         // Arrange
//         if (setProperty) {
//             System.setProperty(key, expected);
//         }
//         // Act
//         String actual = OptionHelper.getSystemProperty(key, def);
//         // Assert
//         assertEquals(expected, actual, () -> "Failed for key='" + key + "': " + description);
//     }

//     @Test
//     void testGetSystemProperty_NullKey_ThrowsNullPointerException() {
//         // The JDK's System.getProperty throws NPE when key is null; OptionHelper does not catch it.
//         assertThrows(NullPointerException.class, () -> OptionHelper.getSystemProperty(null, "anyDefault"), "Passing a null key should propagate NullPointerException");
//     }

//     @Test
//     void testGetSystemProperty_SecurityException_ReturnsDefault() {
//         // Arrange: block access to "secure.property"
//         System.setSecurityManager(new RestrictiveSecurityManager("secure.property"));
//         // Act
//         String result = OptionHelper.getSystemProperty("secure.property", "secureDefault");
//         // Assert
//         assertEquals("secureDefault", result, "When a SecurityException occurs, the method should return the supplied default");
//     }

//     @Test
//     void testGetSystemProperty_SecurityException_WithNullDefault_ReturnsNull() {
//         // Arrange: block access to "secure.property.nullDef"
//         System.setSecurityManager(new RestrictiveSecurityManager("secure.property.nullDef"));
//         // Act
//         String result = OptionHelper.getSystemProperty("secure.property.nullDef", null);
//         // Assert
//         assertNull(result, "When a SecurityException occurs and the default is null, the method should return null");
//     }
}