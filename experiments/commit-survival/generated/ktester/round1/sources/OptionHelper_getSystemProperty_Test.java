package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.security.Permission;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OptionHelper_getSystemProperty_Test {

    /**
     * Preserve the original security manager so we can restore it after the suite.
     */
    private static SecurityManager originalSecurityManager;

    /**
     * Key used in the tests – choose a name that is unlikely to clash with real JVM properties.
     */
    private static final String TEST_KEY = "optionhelper.test.key";

    @BeforeAll
    static void setupBeforeAll() {
        // Save the current security manager (may be null) so we can put it back later.
        originalSecurityManager = System.getSecurityManager();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the test property is not present before each test.
        System.clearProperty(TEST_KEY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any property we may have set.
        System.clearProperty(TEST_KEY);
        // Remove any custom security manager that a test may have installed.
        System.setSecurityManager(originalSecurityManager);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original security manager (or null) to avoid side‑effects for other tests.
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Provides a stream of arguments for normal (non‑exceptional) scenarios.
     * Each argument consists of:
     *   - key   : the system‑property key to query
     *   - def   : the default value supplied to the method
     *   - expected : the value that should be returned by getSystemProperty
     *   - propertyValue : the value to set for the property before invoking the method.
     *                     If null, the property is left unset.
     */
    private static Stream<Arguments> provideGetSystemPropertyCases() {
        return Stream.of(// existing property, default ignored
        Arguments.of("test.property.existing", "defaultValue", "existingValue", "existingValue"), // missing property, default returned
        Arguments.of("test.property.missing", "defaultValue", "defaultValue", null), // property exists, default is null -> property value wins
        Arguments.of("test.property.nullDefault.exist", null, "presentValue", "presentValue"), // property missing, default null -> null returned
        Arguments.of("test.property.nullDefault.missing", null, null, null), // default empty string, property missing -> empty string returned
        Arguments.of("test.property.emptyDefault", "", "", null), // empty key, property missing -> default returned
        Arguments.of("", "defaultForEmptyKey", "defaultForEmptyKey", null), // property exists with empty value -> empty string returned (default ignored)
        Arguments.of("test.property.emptyValue", "fallback", "", ""), // whitespace key (treated as normal key, not set) -> default returned
        Arguments.of("test.property.whitespaceKey", "defWhitespace", "defWhitespace", null), // special Unicode characters in property value
        Arguments.of("test.property.specialChars", "defSpecial", "spécïål_值", "spécïål_值"));
    }

    @Test
    void getSystemProperty_returnsValueWhenPresent() {
        // given
        String expected = "someValue";
        System.setProperty(TEST_KEY, expected);
        // when
        String actual = OptionHelper.getSystemProperty(TEST_KEY, "default");
        // then
        assertEquals(expected, actual, "Should return the system property value when it exists");
    }

    @Test
    void getSystemProperty_returnsDefaultWhenAbsent() {
        // given – the property is not set (ensured by @BeforeEach)
        // when
        String actual = OptionHelper.getSystemProperty(TEST_KEY, "default");
        // then
        assertEquals("default", actual, "Should return the supplied default when the property is missing");
    }

    @Test
    void getSystemProperty_returnsNullDefaultWhenAbsentAndDefaultIsNull() {
        // given – property absent, default is null
        // when
        String actual = OptionHelper.getSystemProperty(TEST_KEY, null);
        // then
        assertNull(actual, "Should return null when the property is missing and default is null");
    }

    @Test
    void getSystemProperty_returnsDefaultWhenSecurityExceptionIsThrown() {
        // given – install a SecurityManager that forbids property access
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPropertyAccess(String key) {
                throw new SecurityException("Access to property '" + key + "' is denied by test SecurityManager");
            }
        });
        // The property may or may not be set – it does not matter because the SecurityManager blocks access.
        System.setProperty(TEST_KEY, "shouldNotBeSeen");
        // when
        String actual = OptionHelper.getSystemProperty(TEST_KEY, "fallback");
        // then
        assertEquals("fallback", actual, "When a SecurityException occurs, the method should swallow it and return the default value");
    }

    @ParameterizedTest(name = "[{index}] key=''{0}'', def=''{1}'', expected=''{2}'' – {3}")
    @MethodSource("provideGetSystemPropertyCases")
    void getSystemProperty_variousScenarios(String key, String def, String expected, String propertyValue) {
        // Arrange: set or clear the system property according to the test data
        if (propertyValue != null) {
            System.setProperty(key, propertyValue);
        } else {
            System.clearProperty(key);
        }
        try {
            // Act
            String actual = OptionHelper.getSystemProperty(key, def);
            // Assert
            if (expected == null) {
                assertNull(actual, "Expected null when property is missing and default is null");
            } else {
                assertEquals(expected, actual, () -> String.format("For key='%s' and def='%s' expected '%s' but got '%s'", key, def, expected, actual));
            }
        } finally {
            // Clean‑up: ensure the property does not leak to other tests
            if (propertyValue != null) {
                System.clearProperty(key);
            }
        }
    }

    @Test
    void getSystemProperty_propagatesNullPointerExceptionWhenKeyIsNull() {
        // given
        String def = "anyDefault";
        // when / then
        assertThrows(NullPointerException.class, () -> OptionHelper.getSystemProperty(null, def), "When the key argument is null, System.getProperty throws NullPointerException which should propagate");
    }

    @Test
    void getSystemProperty_returnsDefaultWhenSecurityManagerBlocksAccess() {
        // given – a SecurityManager that throws SecurityException for any property access
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPropertyAccess(String key) {
                throw new SecurityException("Access denied for key: " + key);
            }
        });
        String key = "test.property.secure";
        String fallback = "fallbackValue";
        // even if we set a value, the SecurityManager will prevent its retrieval
        System.setProperty(key, "shouldNotBeSeen");
        // when
        String actual = OptionHelper.getSystemProperty(key, fallback);
        // then
        assertEquals(fallback, actual, "When a SecurityException occurs, the method should swallow it and return the supplied default value");
    }
}
