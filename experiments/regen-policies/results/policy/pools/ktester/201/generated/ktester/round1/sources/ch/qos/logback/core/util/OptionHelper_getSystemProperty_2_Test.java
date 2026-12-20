package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class OptionHelper_getSystemProperty_2_Test {

    private static SecurityManager originalSecurityManager;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original SecurityManager (may be null)
        originalSecurityManager = System.getSecurityManager();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the test does not inherit a custom SecurityManager from previous tests
        System.setSecurityManager(originalSecurityManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any system properties that might have been set during a test.
        // System.clearProperty throws IllegalArgumentException for empty or blank keys,
        // so we only clear keys that are non‑blank.
        String[] keys = { "test.key", "secure.key", "test.property", "non.existent.property", "any.key", // The following keys are intentionally non‑blank; blank/empty keys are omitted.
        // blank (will be skipped)
        "   ", // empty (will be skipped)
        "", "special!@#%&*()", "unicodeKey\u2603", "empty.value.property", "propertyWithTrailingSpace " };
        for (String key : keys) {
            if (key != null && !key.isBlank()) {
                System.clearProperty(key);
            }
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original SecurityManager for the JVM
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Provides test data for normal and edge‑case keys where the property
     * is expected to be returned (including an empty string value).
     */
    private static Stream<Arguments> normalKeyProvider() {
        return Stream.of(// key, value to set, expected result
        Arguments.of("test.property", "testValue", "testValue"), Arguments.of("non.existent.property", null, null), Arguments.of("", "emptyKey", "emptyKey"), Arguments.of("   ", "spaceKey", "spaceKey"), Arguments.of("special!@#%&*()", "specialValue", "specialValue"), Arguments.of("unicodeKey\u2603", "unicodeValue", "unicodeValue"), // empty string value
        Arguments.of("empty.value.property", "", ""), Arguments.of("propertyWithTrailingSpace ", "trailing", "trailing"));
    }

    @Test
    void testGetSystemPropertyReturnsValue() {
        // Arrange
        System.setProperty("test.key", "expectedValue");
        // Act
        String result = OptionHelper.getSystemProperty("test.key");
        // Assert
        assertEquals("expectedValue", result);
    }

    @Test
    void testGetSystemPropertyReturnsNullWhenNotSet() {
        // Ensure the property is not present
        System.clearProperty("test.key");
        // Act
        String result = OptionHelper.getSystemProperty("test.key");
        // Assert
        assertNull(result);
    }

    @Test
    void testGetSystemPropertyReturnsNullWhenSecurityException() {
        // Arrange: install a SecurityManager that forbids access to "secure.key"
        SecurityManager restrictiveManager = new SecurityManager() {

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPropertyAccess(String key) {
                if ("secure.key".equals(key)) {
                    throw new SecurityException("Access denied for key: " + key);
                }
            }
        };
        // Some JDK versions no longer allow installing a SecurityManager.
        // If that is the case we simply skip this test.
        try {
            System.setSecurityManager(restrictiveManager);
        } catch (UnsupportedOperationException e) {
            // Skip the test on JDKs where SecurityManager cannot be set.
            return;
        }
        System.setProperty("secure.key", "shouldNotBeSeen");
        try {
            // Act
            String result = OptionHelper.getSystemProperty("secure.key");
            // Assert
            assertNull(result, "When a SecurityException is thrown, the method should return null");
        } finally {
            // Ensure the original SecurityManager is restored even if the test fails
            System.setSecurityManager(originalSecurityManager);
        }
    }

    @ParameterizedTest(name = "[{index}] key=''{0}'' → expected=''{2}''")
    @MethodSource("normalKeyProvider")
    void testGetSystemPropertyVariousKeys(String key, String valueToSet, String expected) {
        // Arrange: set the property only if a non‑null value is supplied.
        if (valueToSet != null) {
            System.setProperty(key, valueToSet);
        } else {
            // Ensure the property is absent
            System.clearProperty(key);
        }
        // Act
        String result = OptionHelper.getSystemProperty(key);
        // Assert
        assertEquals(expected, result, "Unexpected result for key: '" + key + "'");
    }

    @Test
    void testGetSystemPropertyReturnsNullWhenSecurityExceptionForAnyKey() {
        // Install a SecurityManager that throws for *any* property access
        SecurityManager alwaysRejecting = new SecurityManager() {

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPropertyAccess(String key) {
                throw new SecurityException("Access denied for key: " + key);
            }
        };
        try {
            System.setSecurityManager(alwaysRejecting);
        } catch (UnsupportedOperationException e) {
            // Skip the test on JDKs where SecurityManager cannot be set.
            return;
        }
        System.setProperty("any.key", "shouldBeHidden");
        try {
            // Act
            String result = OptionHelper.getSystemProperty("any.key");
            // Assert
            assertNull(result, "Method should return null when a SecurityException is thrown");
        } finally {
            System.setSecurityManager(originalSecurityManager);
        }
    }

    @Test
    void testGetSystemPropertyThrowsNullPointerExceptionWhenKeyIsNull() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> OptionHelper.getSystemProperty(null), "Passing a null key should propagate NullPointerException");
    }
}
