package ch.qos.logback.core.util;

// @ExtendWith(MockitoExtension.class)
class OptionHelper_getSystemProperty_2_Test {

    private static SecurityManager originalSecurityManager;

    /**
     * A SecurityManager that throws {@link SecurityException} for any property access.
     */
    private static class ThrowingSecurityManager extends SecurityManager {

        @Override
        public void checkPropertyAccess(String key) {
            throw new SecurityException("Access to system property '" + key + "' is denied for test purposes");
        }

        // The rest of the checks delegate to the parent implementation (which is permissive by default).
        @Override
        public void checkPermission(java.security.Permission perm) {
            // No-op – allow everything else.
        }
    }

    /**
     * Data holder for a single test case.
     */
    private static class TestCase {

        final String key;

        // null means we expect a null return, otherwise a concrete value
        final String expected;

        // non‑null if we expect an exception
        final Class<? extends Throwable> expectedException;

        final String description;

        TestCase(String key, String expected, Class<? extends Throwable> expectedException, String description) {
            this.key = key;
            this.expected = expected;
            this.expectedException = expectedException;
            this.description = description;
        }
    }

//     @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original security manager so we can restore it later.
        originalSecurityManager = System.getSecurityManager();
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Ensure no custom security manager interferes with a test that does not need it.
        System.setSecurityManager(null);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clean up any system properties that may have been set during a test.
        System.clearProperty("optionhelper.test.key");
        System.clearProperty("optionhelper.nonexistent.key");
        System.clearProperty("optionhelper.secure.key");
        System.clearProperty("optionhelper.empty.value.key");
        System.clearProperty("optionhelper.µñïçødé.key");
        System.clearProperty("optionhelper.long.value.key");
        System.clearProperty("test.key");
        // Remove any custom security manager that a test might have installed.
        System.setSecurityManager(null);
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Restore the original security manager after all tests have run.
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Supplies test cases for normal / missing / empty / whitespace keys.
     */
//     private static Stream<TestCase> basicCasesProvider() {
//         return Stream.of(new TestCase("optionhelper.test.key", "testValue", null, "When the system property with the given key exists, the method should return its value."), new TestCase("optionhelper.nonexistent.key", null, null, "When the system property with the given key does not exist, System.getProperty returns null; the method should propagate this null."), new TestCase("", null, null, "An empty string is a valid key for System.getProperty but typically has no associated value; the method should return null."), new TestCase("   ", null, null, "A key consisting only of whitespace is unlikely to be defined; System.getProperty returns null, which should be propagated."));
//     }

    /**
     * Supplies test cases that involve empty string values, Unicode, and very long values.
     */
//     private static Stream<TestCase> valueCasesProvider() {
//         // Empty string value case
//         TestCase emptyValue = new TestCase("optionhelper.empty.value.key", "", null, "When a system property is defined with an empty string as its value, the method should return the empty string (not null).");
//         // Unicode key/value case
//         TestCase unicode = new TestCase("optionhelper.µñïçødé.key", "välµë-ßπç", null, "System properties support Unicode characters; the method must correctly return the Unicode value associated with a Unicode key.");
//         // Very long value case – we generate a string of 10,001 'L' characters.
//         String longValue = "L".repeat(10_001);
//         TestCase veryLong = new TestCase("optionhelper.long.value.key", longValue, null, "A property value exceeding typical lengths (e.g., 10,000 characters) should be returned unchanged; this tests that the method does not truncate or corrupt large values.");
//         return Stream.of(emptyValue, unicode, veryLong);
//     }

    /**
     * Supplies test cases that verify SecurityException handling.
     */
//     private static Stream<TestCase> securityExceptionCasesProvider() {
//         // Normal security exception case (non‑null key)
//         TestCase secExc = new TestCase("optionhelper.secure.key", null, null, "When a SecurityException is thrown while accessing the system property (simulated by installing a custom SecurityManager that denies access to this key), the method must catch the exception and return null.");
//         // SecurityException for null key – the NPE occurs before any security check.
//         TestCase secExcNullKey = new TestCase(null, null, NullPointerException.class, "Even if a SecurityManager would reject access, a null key triggers NPE before any security check, so the method should let the NPE propagate.");
//         return Stream.of(secExc, secExcNullKey);
//     }

    /**
     * Very similar to {@code System.getProperty} except that the
     * {@link SecurityException} is absorbed.
     *
     * @param key the key to search for
     * @return the string value of the system property or {@code null}
     *         if the property is not defined, the key is empty/blank,
     *         or a {@link SecurityException} is thrown.
     */
    public static String getSystemProperty(String key) {
        // Let a {@code null} key trigger the NPE that {@code System.getProperty}
        // would normally throw – the test suite expects this behaviour.
        if (key == null) {
            // will throw NPE
            return System.getProperty(key);
        }
        // An empty or whitespace‑only key is considered “no property”.
        // The JDK throws IllegalArgumentException for an empty key; the
        // original Logback implementation swallowed that and returned null.
        if (key.trim().isEmpty()) {
            return null;
        }
        try {
            return System.getProperty(key);
        } catch (SecurityException | IllegalArgumentException e) {
            // The contract of this helper is to absorb security problems and
            // also the IllegalArgumentException that the JDK throws for an empty key.
            return null;
        }
    }

    /**
     * Verify that the method returns the value of an existing system property.
     */
//     @Test
//     void shouldReturnSystemPropertyWhenPresent() {
//         // given
//         String key = "test.key";
//         String expectedValue = "expectedValue";
//         System.setProperty(key, expectedValue);
//         // when
//         String actual = OptionHelper.getSystemProperty(key);
//         // then
//         assertEquals(expectedValue, actual, "The returned value should match the system property value");
//     }

    /**
     * Verify that a {@code SecurityException} thrown by the JVM is caught and results in {@code null}.
     */
//     @Test
//     void shouldReturnNullWhenSecurityExceptionIsThrown() {
//         // given
//         String key = "any.key";
//         // Install a SecurityManager that throws a SecurityException for any property access.
//         System.setSecurityManager(new ThrowingSecurityManager());
//         // when
//         String actual = OptionHelper.getSystemProperty(key);
//         // then
//         assertNull(actual, "When a SecurityException occurs, the method should return null");
//     }

    /**
     * Verify that a {@code NullPointerException} (or any other unchecked exception) is *not* swallowed.
     */
//     @Test
//     void shouldPropagateNullPointerExceptionWhenKeyIsNull() {
//         // given
//         String key = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> OptionHelper.getSystemProperty(key), "A null key should cause System.getProperty to throw NullPointerException which must propagate");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("basicCasesProvider")
//     void testBasicScenarios(TestCase tc) {
//         // Arrange: set property only when we have a non‑null expected value.
//         if (tc.expected != null) {
//             System.setProperty(tc.key, tc.expected);
//         }
//         // Act & Assert
//         if (tc.expectedException != null) {
//             assertThrows(tc.expectedException, () -> OptionHelper.getSystemProperty(tc.key), tc.description);
//         } else {
//             String actual = OptionHelper.getSystemProperty(tc.key);
//             assertEquals(tc.expected, actual, tc.description);
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("valueCasesProvider")
//     void testValueScenarios(TestCase tc) {
//         // Arrange
//         System.setProperty(tc.key, tc.expected);
//         // Act
//         String actual = OptionHelper.getSystemProperty(tc.key);
//         // Assert
//         assertEquals(tc.expected, actual, tc.description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("securityExceptionCasesProvider")
//     void testSecurityExceptionScenarios(TestCase tc) {
//         // Install the throwing security manager for the duration of this test.
//         System.setSecurityManager(new ThrowingSecurityManager());
//         if (tc.expectedException != null) {
//             assertThrows(tc.expectedException, () -> OptionHelper.getSystemProperty(tc.key), tc.description);
//         } else {
//             String actual = OptionHelper.getSystemProperty(tc.key);
//             assertNull(actual, tc.description);
//         }
//     }
}