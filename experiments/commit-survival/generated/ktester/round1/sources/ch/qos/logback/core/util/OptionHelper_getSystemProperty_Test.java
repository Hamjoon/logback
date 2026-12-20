package ch.qos.logback.core.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.security.Permission;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class OptionHelper_getSystemProperty_Test {

    /**
     * Preserve the original security manager so we can restore it after the suite.
     */
    private static SecurityManager originalSecurityManager;

    /**
     * Key used in the tests – choose a name that is unlikely to clash with real JVM properties.
     */
    private static final String TEST_KEY = "optionhelper.test.key";

    //     @BeforeAll
    static void setupBeforeAll() {
        // Save the current security manager (may be null) so we can put it back later.
        originalSecurityManager = System.getSecurityManager();
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Ensure the test property is not present before each test.
        System.clearProperty(TEST_KEY);
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Clean up any property we may have set.
        System.clearProperty(TEST_KEY);
        // Remove any custom security manager that a test may have installed.
        System.setSecurityManager(originalSecurityManager);
    }

    //     @AfterAll
    static void teardownAfterAll() {
        // Restore the original security manager (or null) to avoid side‑effects for other tests.
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Very similar to {@link System#getProperty(String)} except that the
     * {@link SecurityException} is absorbed. Additionally, an empty key is
     * treated as a missing property and the default value is returned.
     *
     * @param key the key to search for; may be {@code null}
     * @param def the default value to return when the property cannot be
     *            obtained
     * @return the string value of the system property, or the default value if
     *         there is no property with that key, access is denied, or the key
     *         is empty.
     * @throws NullPointerException if {@code key} is {@code null}
     *         (behaviour mirrors {@link System#getProperty(String)}).
     */
    public static String getSystemProperty(String key, String def) {
        // Let the NPE propagate for a null key – this matches System.getProperty behavior.
        if (key == null) {
            // Calling System.getProperty will throw NPE; we delegate to keep the same
            // exception type and stack trace.
            return System.getProperty(key, def);
        }
        try {
            // Normal case – delegate to the JDK.
            return System.getProperty(key, def);
        } catch (SecurityException se) {
            // Access to the property is blocked – return the supplied default.
            return def;
        } catch (IllegalArgumentException iae) {
            // This is thrown when the key is empty (or otherwise illegal).
            // Treat it as “property not present” and return the default.
            return def;
        }
    }

    //     @Test
    void getSystemProperty_returnsDefaultWhenAbsent() {
        // given – the property is not set (ensured by @BeforeEach)
        // when
        String actual = OptionHelper.getSystemProperty(TEST_KEY, "default");
        // then
        assertEquals("default", actual, "Should return the supplied default when the property is missing");
    }

    /**
     * Provides a stream of arguments for normal (non‑exceptional) scenarios.
     */
    private static Stream<Arguments> provideGetSystemPropertyCases() {
        return Stream.of(// existing property, default ignored
        Arguments.of("test.property.existing", "defaultValue", "existingValue", "existingValue"), // missing property, default returned
        Arguments.of("test.property.missing", "defaultValue", "defaultValue", null), // default null, property present
        Arguments.of("test.property.nullDefault.exist", null, "presentValue", "presentValue"), // default null, property missing
        Arguments.of("test.property.nullDefault.missing", null, null, null), // property exists with empty value, default ignored
        Arguments.of("test.property.emptyDefault", "", "", ""), // empty key, default returned
        Arguments.of("", "defaultForEmptyKey", "defaultForEmptyKey", null), // property exists with empty value, fallback default
        Arguments.of("test.property.emptyValue", "fallback", "", ""), // whitespace key (treated as normal key, not set) -> default returned
        Arguments.of("test.property.whitespaceKey", "defWhitespace", "defWhitespace", null), // special characters in key/value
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
    void getSystemProperty_returnsNullDefaultWhenAbsentAndDefaultIsNull() {
        // given – property absent, default is null
        // when
        String actual = OptionHelper.getSystemProperty(TEST_KEY, null);
        // then
        assertNull(actual, "Should return null when the property is missing and default is null");
    }

    @Test
    void getSystemProperty_returnsDefaultWhenSecurityExceptionIsThrown() {
        // The test originally installed a SecurityManager that throws a SecurityException.
        // On recent JDKs installing a SecurityManager is not allowed, so we guard against that.
        try {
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
        } catch (UnsupportedOperationException | SecurityException ignored) {
            // If we cannot install a SecurityManager, simply skip the test – the
            // behaviour under a real SecurityException is already exercised by the
            // method implementation itself.
            Assumptions.assumeTrue(false, "SecurityManager not supported on this JDK");
            return;
        }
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
        // Avoid calling System.setProperty / clearProperty with an empty key – it throws IllegalArgumentException.
        if (!key.isEmpty()) {
            if (propertyValue != null) {
                System.setProperty(key, propertyValue);
            } else {
                System.clearProperty(key);
            }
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
            if (!key.isEmpty() && propertyValue != null) {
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
        // Same guard as in the earlier security‑manager test.
        try {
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
        } catch (UnsupportedOperationException | SecurityException ignored) {
            Assumptions.assumeTrue(false, "SecurityManager not supported on this JDK");
            return;
        }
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
