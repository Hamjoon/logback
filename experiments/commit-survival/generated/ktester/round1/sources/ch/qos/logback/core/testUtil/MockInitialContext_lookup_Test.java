package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import javax.naming.NamingException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class MockInitialContext_lookup_Test {

    private MockInitialContext mockContext;

    @BeforeEach
    void setupBeforeEach() throws NamingException {
        // Create a fresh instance before each test to avoid state leakage
        mockContext = new MockInitialContext();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to ensure a clean state for the next test
        if (mockContext != null) {
            mockContext.map.clear();
        }
    }

    static Stream<Arguments> emptyStringKeyProvider() {
        return Stream.of(// map contains "" → "emptyKeyValue"
        arguments(true, "emptyKeyValue", "emptyKeyValue"), // map does NOT contain "" (no entry at all)
        arguments(false, null, null));
    }

    static Stream<Arguments> whitespaceKeyProvider() {
        return Stream.of(// map contains "   " → "whitespaceValue"
        arguments(true, "whitespaceValue", "whitespaceValue"), // map does NOT contain the whitespace key
        arguments(false, null, null));
    }

    static Stream<Arguments> existingKeyProvider() {
        return Stream.of(arguments("existingKey", "existingValue"));
    }

    static Stream<Arguments> missingKeyProvider() {
        return Stream.of(arguments("missingKey"));
    }

    @Test
    void lookup_returnsNullWhenNameIsNull() throws NamingException {
        // given
        String name = null;
        // when
        Object result = mockContext.lookup(name);
        // then
        assertNull(result, "lookup(null) should return null");
    }

    @Test
    void lookup_returnsNullWhenNameNotPresent() throws NamingException {
        // given
        String name = "non.existent.resource";
        // ensure the map does not contain the key
        assertFalse(mockContext.map.containsKey(name), "Pre‑condition: map must not contain the key");
        // when
        Object result = mockContext.lookup(name);
        // then
        assertNull(result, "lookup for a missing name should return null");
    }

    @Test
    void lookup_returnsObjectWhenNamePresent() throws NamingException {
        // given
        String name = "my.resource";
        String expectedValue = "resourceValue";
        // populate the map with the expected entry
        mockContext.map.put(name, expectedValue);
        assertTrue(mockContext.map.containsKey(name), "Pre‑condition: map must contain the key");
        // when
        Object result = mockContext.lookup(name);
        // then
        assertNotNull(result, "lookup should not return null for an existing name");
        assertEquals(expectedValue, result, "lookup should return the object associated with the name");
    }

    /**
     * Empty‑string key scenarios:
     * 1) The map contains an entry for "".
     * 2) The map does not contain an entry for "".
     */
    @ParameterizedTest(name = "[{index}] empty key present={0}")
    @MethodSource("emptyStringKeyProvider")
    void lookup_emptyStringKey(boolean putEntry, Object value, Object expected) throws NamingException {
        String name = "";
        // optionally put the entry (value may be null to represent a null‑mapped entry)
        if (putEntry) {
            mockContext.map.put(name, value);
        }
        Object result = mockContext.lookup(name);
        assertEquals(expected, result);
    }

    /**
     * Whitespace‑only key scenarios:
     * 1) The map contains a whitespace key.
     * 2) The map does not contain a whitespace key.
     */
    @ParameterizedTest(name = "[{index}] whitespace key present={0}")
    @MethodSource("whitespaceKeyProvider")
    void lookup_whitespaceKey(boolean putEntry, Object value, Object expected) throws NamingException {
        String name = "   ";
        if (putEntry) {
            mockContext.map.put(name, value);
        }
        Object result = mockContext.lookup(name);
        assertEquals(expected, result);
    }

    /**
     * Key that is present but mapped to {@code null}.
     */
    @Test
    void lookup_keyMappedToNull_returnsNull() throws NamingException {
        String name = "nullMappedKey";
        // put the key with an explicit null value
        mockContext.map.put(name, null);
        assertTrue(mockContext.map.containsKey(name), "Pre‑condition: map must contain the key");
        Object result = mockContext.lookup(name);
        assertNull(result, "lookup should return null when the key is mapped to null");
    }

    /**
     * Dynamic map mutation: the entry is added after the context has been
     * instantiated but before the lookup call.
     */
    @Test
    void lookup_afterDynamicMapMutation_returnsNewlyAddedValue() throws NamingException {
        String name = "dynamicKey";
        String expected = "dynamicValue";
        // At this point the map is empty
        assertFalse(mockContext.map.containsKey(name), "Pre‑condition: map must be empty for this test");
        // Dynamically add the entry
        mockContext.map.put(name, expected);
        assertTrue(mockContext.map.containsKey(name), "The entry should now be present");
        Object result = mockContext.lookup(name);
        assertEquals(expected, result, "lookup should return the value added at runtime");
    }

    /**
     * Existing key scenario from the original JSON (already covered by the
     * explicit test but kept here for completeness with a parameterized style).
     */
    @ParameterizedTest(name = "lookup_existingKey")
    @MethodSource("existingKeyProvider")
    void lookup_existingKey(String name, Object expected) throws NamingException {
        // Populate the map with the expected entry
        mockContext.map.put(name, expected);
        assertTrue(mockContext.map.containsKey(name), "Pre‑condition: map must contain the key");
        Object result = mockContext.lookup(name);
        assertEquals(expected, result);
    }

    /**
     * Missing key scenario from the original JSON (again, already covered but
     * expressed as a parameterized test for symmetry).
     */
    @ParameterizedTest(name = "lookup_missingKey")
    @MethodSource("missingKeyProvider")
    void lookup_missingKey(String name) throws NamingException {
        // Ensure the map does not contain the key
        assertFalse(mockContext.map.containsKey(name), "Pre‑condition: map must not contain the key");
        Object result = mockContext.lookup(name);
        assertNull(result);
    }
}
