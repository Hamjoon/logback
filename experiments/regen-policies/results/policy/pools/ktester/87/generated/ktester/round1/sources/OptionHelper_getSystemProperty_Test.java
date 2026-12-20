package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OptionHelper_getSystemProperty_Test {

    private static SecurityManager originalSecurityManager;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original SecurityManager so we can restore it later (if any).
        originalSecurityManager = System.getSecurityManager();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure no leftover SecurityManager interferes with the normal tests.
        System.setSecurityManager(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any system properties that might have been set during a test.
        System.clearProperty("test.key");
        System.clearProperty("another.key");
        System.clearProperty("empty.key");
        // Additional keys used in parameterized tests are cleared inside the tests themselves.
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original SecurityManager after all tests have run.
        System.setSecurityManager(originalSecurityManager);
    }

    private static Stream<Arguments> normalBehaviorProvider() {
        return Stream.of(// key present → return its value
        Arguments.of("test.key.present", "defaultValue", "presentValue", true, "presentValue"), // key absent → return default
        Arguments.of("test.key.absent", "fallbackValue", "fallbackValue", false, null), // key absent & default is null → return null
        Arguments.of("test.key.absent2", null, null, false, null));
    }

    private static Stream<Arguments> securityManagerProvider() {
        return Stream.of(Arguments.of("secure.key", "secureDefault", "secureDefault"));
    }

    private static Stream<Arguments> emptyStringKeyProvider() {
        return Stream.of(// Property exists for the key
        Arguments.of("empty.key", "emptyKeyDefault", "emptyKeyValue", true, "emptyKeyValue"), // No property for the key → default
        Arguments.of("empty.key", "emptyKeyDefault", "emptyKeyDefault", false, null));
    }

    private static Stream<Arguments> emptyValueProvider() {
        return Stream.of(// default provided but property is empty → return empty string
        Arguments.of("empty.value.key", "fallback", ""), // default is null but property is empty → still return empty string
        Arguments.of("empty.value.key", null, ""));
    }

    private static Stream<Arguments> specialKeyProvider() {
        return Stream.of(// key with leading/trailing spaces, property present
        Arguments.of("  spaced key  ", "defaultSpaced", "spacedValue", true, "spacedValue"), // key with special characters, property absent → default
        Arguments.of("special!@#%&*key", "defaultSpecial", "defaultSpecial", false, null));
    }

    @Test
    void returnsSystemPropertyWhenPresent() {
        String key = "test.key";
        String expected = "valueFromSystem";
        System.setProperty(key, expected);
        try {
            String actual = OptionHelper.getSystemProperty(key, "default");
            assertEquals(expected, actual, "Should return the system property value when it exists");
        } finally {
            System.clearProperty(key);
        }
    }

    @Test
    void returnsDefaultWhenPropertyAbsent() {
        String key = "non.existent.key";
        String defaultValue = "fallback";
        System.clearProperty(key);
        String actual = OptionHelper.getSystemProperty(key, defaultValue);
        assertEquals(defaultValue, actual, "Should return the default value when property is not defined");
    }

    @Test
    void throwsNullPointerExceptionWhenKeyIsNull() {
        String key = null;
        String defaultValue = "ignored";
        assertThrows(NullPointerException.class, () -> OptionHelper.getSystemProperty(key, defaultValue), "A null key should propagate NullPointerException from System.getProperty");
    }

    // ---------- Normal behavior ----------
    @ParameterizedTest(name = "[{index}] key=''{0}'', def=''{1}'' → expected=''{2}''")
    @MethodSource("normalBehaviorProvider")
    void normalBehavior(String key, String def, String expected, boolean propertyExists, String propertyValue) {
        if (propertyExists) {
            System.setProperty(key, propertyValue);
        } else {
            System.clearProperty(key);
        }
        try {
            String actual = OptionHelper.getSystemProperty(key, def);
            assertEquals(expected, actual);
        } finally {
            System.clearProperty(key);
        }
    }

    // ---------- Null key handling ----------
    @Test
    void nullKeyPropagatesNullPointerException() {
        String key = null;
        String def = "anyDefault";
        assertThrows(NullPointerException.class, () -> OptionHelper.getSystemProperty(key, def));
    }

    // ---------- Empty string key ----------
    @ParameterizedTest(name = "[{index}] empty key, def=''{1}'', expected=''{2}''")
    @MethodSource("emptyStringKeyProvider")
    void emptyStringKey(String key, String def, String expected, boolean propertyExists, String propertyValue) {
        if (propertyExists) {
            System.setProperty(key, propertyValue);
        } else {
            System.clearProperty(key);
        }
        try {
            String actual = OptionHelper.getSystemProperty(key, def);
            assertEquals(expected, actual);
        } finally {
            System.clearProperty(key);
        }
    }

    // ---------- Property value is empty string ----------
    @ParameterizedTest(name = "[{index}] key=''{0}'', def=''{1}'', expected empty string")
    @MethodSource("emptyValueProvider")
    void propertyValueEmptyString(String key, String def, String expected) {
        System.setProperty(key, "");
        try {
            String actual = OptionHelper.getSystemProperty(key, def);
            assertEquals(expected, actual);
        } finally {
            System.clearProperty(key);
        }
    }

    // ---------- Key containing whitespace and special characters ----------
    @ParameterizedTest(name = "[{index}] key=''{0}'', def=''{1}'', expected=''{2}''")
    @MethodSource("specialKeyProvider")
    void specialKeyHandling(String key, String def, String expected, boolean propertyExists, String propertyValue) {
        if (propertyExists) {
            System.setProperty(key, propertyValue);
        } else {
            System.clearProperty(key);
        }
        try {
            String actual = OptionHelper.getSystemProperty(key, def);
            assertEquals(expected, actual);
        } finally {
            System.clearProperty(key);
        }
    }
}
