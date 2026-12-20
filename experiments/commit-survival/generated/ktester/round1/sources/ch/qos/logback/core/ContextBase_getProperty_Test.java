package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ContextBase_getProperty_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // Use the regular ContextBase – its constructor initialises the collision maps.
        context = new ContextBase();
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly required.
        context = null;
        context = null;
    }

    private static Stream<Arguments> simpleCasesProvider() {
        return Stream.of(// key, pre‑setup action (lambda), expected result, description
        Arguments.of("customKey", (Runnable) () -> {
        }, "customValue", "Normal key with a stored value."), Arguments.of("missingKey", (Runnable) () -> {
        }, null, "Missing key should return null."), Arguments.of("", (Runnable) () -> {
        }, "emptyValue", "Empty string key with stored value."), Arguments.of("   ", (Runnable) () -> {
        }, "spacesValue", "Whitespace‑only key with stored value."));
    }

    @Test
    void getProperty_returnsContextName_whenKeyIsContextName() {
        // Arrange
        String expectedName = "myContext";
        context.setName(expectedName);
        // Act
        String actual = context.getProperty(CoreConstants.CONTEXT_NAME_KEY);
        // Assert
        assertEquals(expectedName, actual, "When the key equals CONTEXT_NAME_KEY the context name should be returned.");
    }

    @Test
    void getProperty_returnsStoredProperty_forCustomKey() {
        // Arrange
        String key = "customKey";
        String value = "customValue";
        context.putProperty(key, value);
        // Act
        String actual = context.getProperty(key);
        // Assert
        assertEquals(value, actual, "The value previously put with putProperty should be returned by getProperty.");
    }

    @Test
    void getProperty_returnsNull_whenKeyIsAbsent() {
        // Arrange
        String absentKey = "doesNotExist";
        // Act
        String actual = context.getProperty(absentKey);
        // Assert
        assertNull(actual, "getProperty should return null for a key that has never been stored.");
    }

    @Test
    void getProperty_doesNotLeakHostname_whenKeyIsNotHostname() {
        // This test ensures that the HOSTNAME branch is not taken for unrelated keys.
        // We cannot reliably assert the exact hostname (it is platform dependent),
        // but we can verify that a non‑hostname key does not return a non‑null
        // value unless we have stored one.
        String key = "someOtherKey";
        assertNull(context.getProperty(key), "Unexpected non‑null value for a key that was never set.");
    }

    @Test
    void getProperty_returnsContextName_whenKeyIsContextName_andNameSet() throws Exception {
        // Arrange
        String expectedName = "myContext";
        context.setName(expectedName);
        // Act
        String actual = context.getProperty(CoreConstants.CONTEXT_NAME_KEY);
        // Assert
        assertEquals(expectedName, actual, "When the key equals CONTEXT_NAME_KEY the context name should be returned.");
    }

    @Test
    void getProperty_returnsNull_whenKeyIsContextName_andNameNotSet() {
        // No name is set – getName() returns null.
        String actual = context.getProperty(CoreConstants.CONTEXT_NAME_KEY);
        assertNull(actual, "When CONTEXT_NAME_KEY is requested but the name is not set, null should be returned.");
    }

    @Test
    void getProperty_ignoresMapEntryForContextName_whenNameNotSet() {
        // Put a map entry that would clash with the special key.
        context.putProperty(CoreConstants.CONTEXT_NAME_KEY, "someMapValue");
        // Name is still unset → getName() returns null.
        String actual = context.getProperty(CoreConstants.CONTEXT_NAME_KEY);
        assertNull(actual, "Even if a map entry exists for CONTEXT_NAME_KEY, getProperty must return the context name (null here).");
    }

    @Test
    void getProperty_isCaseSensitiveForContextNameKey() {
        // The special check uses exact match; different case falls back to map.
        // different case
        String key = "ContextName";
        // No entry in map → expect null.
        assertNull(context.getProperty(key), "A key that differs in case from CONTEXT_NAME_KEY should not trigger the special branch.");
    }

    @ParameterizedTest
    @ValueSource(strings = { "HOSTNAME", "HoStNaMe", "hostname" })
    void getProperty_returnsHostname_forVariousHostnameKeys(String key) {
        // Act
        String actual = context.getProperty(key);
        // The real hostname is platform dependent, but it must be a non‑null string.
        assertNotNull(actual, "Hostname lookup should never return null.");
        assertFalse(actual.isEmpty(), "Hostname should not be an empty string.");
    }

    @Test
    void getProperty_prefersHostnameOverMapEntry() {
        // Insert a map entry that would clash with the special key.
        context.putProperty(CoreConstants.HOSTNAME_KEY, "fake-host");
        // The method must still delegate to lazyGetHostname().
        String actual = context.getProperty(CoreConstants.HOSTNAME_KEY);
        assertNotNull(actual, "Hostname should be returned even when a map entry exists.");
        assertNotEquals("fake-host", actual, "The returned value must come from lazyGetHostname(), not the map entry.");
    }

    @Test
    void getProperty_returnsNull_whenKeyIsNull() {
        assertNull(context.getProperty(null), "A null key should result in a null return value (no special handling).");
    }

    @Test
    void getProperty_handlesEmptyStringKey_whenStored() {
        context.putProperty("", "emptyValue");
        assertEquals("emptyValue", context.getProperty(""), "Empty string keys are valid and should retrieve the stored value.");
    }

    @Test
    void getProperty_returnsNull_forEmptyStringKey_whenNotStored() {
        assertNull(context.getProperty(""), "Empty string key with no entry should return null.");
    }

    @Test
    void getProperty_handlesWhitespaceOnlyKey() {
        String wsKey = "   ";
        context.putProperty(wsKey, "spacesValue");
        assertEquals("spacesValue", context.getProperty(wsKey), "Whitespace‑only keys should behave like any other string key.");
    }

    @Test
    void getProperty_returnsNull_forKeyWithExplicitNullValue() {
        context.putProperty("nullValueKey", null);
        assertNull(context.getProperty("nullValueKey"), "A key explicitly associated with null must return null.");
    }

    @Test
    void getProperty_returnsNull_afterReset_clearsMap() {
        String key = "customKeyAfterReset";
        context.putProperty(key, "someValue");
        // clears propertyMap
        context.reset();
        assertNull(context.getProperty(key), "After reset() the property map should be empty, so getProperty returns null.");
    }

    @Test
    void getProperty_throwsClassCastException_whenMapContainsNonStringValue() throws Exception {
        // Insert a non‑String value via reflection (the public API only accepts String).
        Field mapField = ContextBase.class.getDeclaredField("propertyMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) mapField.get(context);
        // Bypass generic typing by casting to raw Map.
        @SuppressWarnings("unchecked")
        Map rawMap = map;
        rawMap.put("badKey", Integer.valueOf(42));
        // The cast inside getProperty should now fail.
        assertThrows(ClassCastException.class, () -> context.getProperty("badKey"), "When the stored value is not a String, getProperty must throw ClassCastException.");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("simpleCasesProvider")
    void getProperty_parameterizedSimpleCases(String key, Runnable setup, String expected, String description) {
        // Arrange
        switch(key) {
            case "customKey":
                context.putProperty(key, "customValue");
                break;
            case "":
                context.putProperty(key, "emptyValue");
                break;
            case "   ":
                context.putProperty(key, "spacesValue");
                break;
            default:
        }
        // Act
        String actual = context.getProperty(key);
        // Assert
        assertEquals(expected, actual);
    }
}