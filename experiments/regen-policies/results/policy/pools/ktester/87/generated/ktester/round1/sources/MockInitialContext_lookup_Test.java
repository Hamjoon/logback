package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import javax.naming.NamingException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

class MockInitialContext_lookup_Test {

    private MockInitialContext context;

    @BeforeEach
    void setupBeforeEach() throws NamingException {
        // Create a fresh instance for each test to avoid cross‑test contamination.
        context = new MockInitialContext();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to ensure a clean state for the next test.
        if (context != null) {
            if (context.map != null) {
                context.map.clear();
            }
        }
        context = null;
    }

    static Stream<Arguments> explicitNullValueProvider() {
        return Stream.of(Arguments.of("nullValueKey"));
    }

    static Stream<Arguments> emptyStringKeyProvider() {
        return Stream.of(Arguments.of("", "emptyKeyValue"));
    }

    static Stream<Arguments> whitespaceKeyProvider() {
        return Stream.of(Arguments.of("   ", "whitespaceValue"));
    }

    static Stream<Arguments> nonStringValueProvider() {
        return Stream.of(Arguments.of("integerKey", 42), Arguments.of("listKey", Arrays.asList(1, 2, 3)));
    }

    static Stream<Arguments> caseSensitivityProvider() {
        return Stream.of(Arguments.of("CaseKey", "caseSensitiveValue"), Arguments.of("casekey", null));
    }

    @Test
    @DisplayName("lookup should return null when the name argument is null")
    void lookupReturnsNullWhenNameIsNull() throws NamingException {
        // given
        String name = null;
        // when
        Object result = context.lookup(name);
        // then
        assertNull(result, "lookup(null) should return null");
    }

    @Test
    @DisplayName("lookup should return the mapped object for a known name")
    void lookupReturnsMappedObject() throws NamingException {
        // given
        String key = "service/name";
        String expected = "myService";
        context.map.put(key, expected);
        // when
        Object result = context.lookup(key);
        // then
        assertEquals(expected, result, "lookup should return the object associated with the key");
    }

    @Test
    @DisplayName("lookup should return null when the name is not present in the map")
    void lookupReturnsNullWhenKeyNotPresent() throws NamingException {
        // given
        String unknownKey = "nonexistent";
        // when
        Object result = context.lookup(unknownKey);
        // then
        assertNull(result, "lookup for an unknown key should return null");
    }

    // ---------- Null value stored for a key ----------
    @ParameterizedTest(name = "[{index}] name=''{0}'' -> null (explicit null value)")
    @MethodSource("explicitNullValueProvider")
    void lookupExplicitNullValue(String name) throws NamingException {
        // given
        context.map.put(name, null);
        // when
        Object result = context.lookup(name);
        // then
        assertNull(result, "lookup should return null when the stored value is null");
    }

    // ---------- Empty string key ----------
    @ParameterizedTest(name = "[{index}] empty key returns ''{1}''")
    @MethodSource("emptyStringKeyProvider")
    void lookupEmptyStringKey(String name, Object expected) throws NamingException {
        // given
        context.map.put(name, expected);
        // when
        Object result = context.lookup(name);
        // then
        assertEquals(expected, result, "lookup should correctly handle empty string keys");
    }

    // ---------- Whitespace key ----------
    @ParameterizedTest(name = "[{index}] whitespace key ''{0}'' returns ''{1}''")
    @MethodSource("whitespaceKeyProvider")
    void lookupWhitespaceKey(String name, Object expected) throws NamingException {
        // given
        context.map.put(name, expected);
        // when
        Object result = context.lookup(name);
        // then
        assertEquals(expected, result, "lookup should correctly handle keys consisting only of whitespace");
    }

    // ---------- Non‑String values ----------
    @ParameterizedTest(name = "[{index}] name=''{0}'' returns non‑String value ''{1}''")
    @MethodSource("nonStringValueProvider")
    void lookupNonStringValues(String name, Object expected) throws NamingException {
        // given
        context.map.put(name, expected);
        // when
        Object result = context.lookup(name);
        // then
        assertEquals(expected, result, "lookup should return the exact non‑String object stored in the map");
    }

    // ---------- Empty map ----------
    @Test
    @DisplayName("lookup on an empty map should always return null")
    void lookupOnEmptyMap() throws NamingException {
        // given: context.map is already empty (created fresh in @BeforeEach)
        // when
        Object result = context.lookup("anyKey");
        // then
        assertNull(result, "lookup on an empty map must return null for any non‑null name");
    }

    // ---------- Map set to null (NPE) ----------
    @Test
    @DisplayName("lookup should throw NullPointerException when internal map is null")
    void lookupWhenMapIsNull() {
        // given
        context.map = null;
        // when / then
        assertThrows(NullPointerException.class, () -> context.lookup("someKey"), "lookup should propagate NPE when the internal map is null");
    }

    // ---------- Case‑sensitivity ----------
    @ParameterizedTest(name = "[{index}] lookup ''{0}'' -> {1}")
    @MethodSource("caseSensitivityProvider")
    void lookupCaseSensitivity(String name, Object expected) throws NamingException {
        // given
        context.map.put("CaseKey", "caseSensitiveValue");
        // when
        Object result = context.lookup(name);
        // then
        assertEquals(expected, result, "map is case‑sensitive; mismatched case must yield null");
    }

    // ---------- Very long key ----------
    @Test
    @DisplayName("lookup should handle a very long key string")
    void lookupVeryLongKey() throws NamingException {
        // given
        String longKey = "LooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooongKey";
        String expected = "longKeyValue";
        context.map.put(longKey, expected);
        // when
        Object result = context.lookup(longKey);
        // then
        assertEquals(expected, result, "lookup must correctly handle extremely long keys");
    }

    // ---------- Special characters in key ----------
    @Test
    @DisplayName("lookup should handle keys containing special characters")
    void lookupSpecialCharactersKey() throws NamingException {
        // given
        String specialKey = "key/with\\slashes?&%$#@!";
        String expected = "specialCharValue";
        context.map.put(specialKey, expected);
        // when
        Object result = context.lookup(specialKey);
        // then
        assertEquals(expected, result, "lookup must correctly handle keys with symbols and slashes");
    }

    // ---------- Propagation of runtime exception from map ----------
    @Test
    @DisplayName("lookup should propagate runtime exceptions thrown by map.get")
    void lookupPropagatesRuntimeExceptionFromMap() {
        // given: a mock map whose get method always throws IllegalStateException
        @SuppressWarnings("unchecked")
        Map<String, Object> mockMap = mock(Map.class);
        when(mockMap.get(anyString())).thenThrow(new IllegalStateException("boom"));
        context.map = mockMap;
        // when / then
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> context.lookup("anyKey"), "lookup must propagate unchecked exceptions from the underlying map");
        assertEquals("boom", thrown.getMessage());
    }
}
