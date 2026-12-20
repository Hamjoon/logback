package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import javax.naming.NamingException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class MockInitialContext_lookup_Test {

    private MockInitialContext context;

    @BeforeEach
    void setupBeforeEach() throws NamingException {
        // Create a fresh instance for each test to avoid cross‑test contamination.
        context = new MockInitialContext();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no stale state leaks to the next test.
        context = null;
    }

    /**
     * 1. lookup with existing key (service) **
     */
    private static Stream<Arguments> provideExistingKeyCases() {
        return Stream.of(arguments("service", "serviceObject"));
    }

    /**
     * 2. lookup with empty string key – present vs. absent **
     */
    private static Stream<Arguments> provideEmptyStringKeyCases() {
        return Stream.of(// map contains the empty string key
        arguments("", "emptyKeyObject", true), // map does NOT contain the empty string key
        arguments("", null, false));
    }

    /**
     * 3. lookup with key mapped to null **
     */
    private static Stream<Arguments> provideKeyMappedToNullCases() {
        return Stream.of(arguments("nullValue", null));
    }

    /**
     * 4. lookup after map mutation (dynamic addition) **
     */
    private static Stream<Arguments> provideDynamicMutationCases() {
        return Stream.of(arguments("dynamicKey", "dynamicObject"));
    }

    /**
     * 5. lookup with whitespace key **
     */
    private static Stream<Arguments> provideWhitespaceKeyCases() {
        return Stream.of(arguments("   ", "whitespaceObject"));
    }

    /**
     * 6. lookup with special characters key **
     */
    private static Stream<Arguments> provideSpecialCharKeyCases() {
        return Stream.of(arguments("foo@bar.com", "emailObject"));
    }

    /**
     * 7. lookup with numeric string key returning an Integer **
     */
    private static Stream<Arguments> provideNumericStringKeyCases() {
        return Stream.of(arguments("12345", 67890));
    }

    @Test
    @DisplayName("lookup(null) should return null")
    void lookup_nullName_returnsNull() throws NamingException {
        // Cast null to String to disambiguate between InitialContext.lookup(Name)
        // and MockInitialContext.lookup(String)
        assertNull(context.lookup((String) null), "lookup(null) must return null");
    }

    @Test
    @DisplayName("lookup for a name not present in the map should return null")
    void lookup_missingKey_returnsNull() throws NamingException {
        assertNull(context.lookup("nonexistent"), "lookup of an unknown key must return null");
    }

    @Test
    @DisplayName("lookup for an existing key should return the associated value")
    void lookup_existingKey_returnsValue() throws NamingException {
        // given
        String key = "testKey";
        String expectedValue = "testValue";
        context.map.put(key, expectedValue);
        // when
        Object actual = context.lookup(key);
        // then
        assertEquals(expectedValue, actual, "lookup should return the value stored in the map");
    }

    @Test
    @DisplayName("lookup should correctly return non‑String objects")
    void lookup_existingKey_returnsNonStringObject() throws NamingException {
        // given
        String key = "intKey";
        Integer expectedValue = 42;
        context.map.put(key, expectedValue);
        // when
        Object actual = context.lookup(key);
        // then
        assertEquals(expectedValue, actual, "lookup should return the exact object stored in the map");
    }

    @ParameterizedTest(name = "lookup(''{0}'') should return ''{1}''")
    @MethodSource("provideExistingKeyCases")
    @DisplayName("lookup with existing key")
    void lookup_existingKey_parameterized(String name, Object expected) throws NamingException {
        // pre‑populate the map with the expected mapping
        context.map.put(name, expected);
        assertEquals(expected, context.lookup(name), () -> "Expected lookup to return the value associated with key '" + name + "'");
    }

    @ParameterizedTest(name = "lookup(''{0}'') with prepopulate={2} should return {1}")
    @MethodSource("provideEmptyStringKeyCases")
    @DisplayName("lookup with empty string key")
    void lookup_emptyStringKey(String name, Object expected, boolean prepopulate) throws NamingException {
        if (prepopulate) {
            context.map.put(name, expected);
        }
        Object actual = context.lookup(name);
        if (expected == null) {
            assertNull(actual, "Expected null when the empty string key is not present");
        } else {
            assertEquals(expected, actual, () -> "Expected lookup to return the value for empty string key");
        }
    }

    @ParameterizedTest(name = "lookup(''{0}'') where map entry value is null should return null")
    @MethodSource("provideKeyMappedToNullCases")
    @DisplayName("lookup with key mapped to null")
    void lookup_keyMappedToNull(String name, Object ignored) throws NamingException {
        // put a null value explicitly
        context.map.put(name, null);
        assertNull(context.lookup(name), () -> "lookup should return null when the key '" + name + "' maps to null");
    }

    @ParameterizedTest(name = "lookup after dynamic put(''{0}'',''{1}'')")
    @MethodSource("provideDynamicMutationCases")
    @DisplayName("lookup after map mutation")
    void lookup_dynamicMutation(String name, Object expected) throws NamingException {
        // simulate runtime mutation
        context.map.put(name, expected);
        assertEquals(expected, context.lookup(name), () -> "Lookup should reflect the value added at runtime for key '" + name + "'");
    }

    @ParameterizedTest(name = "lookup(''{0}'') should return ''{1}''")
    @MethodSource("provideWhitespaceKeyCases")
    @DisplayName("lookup with whitespace key")
    void lookup_whitespaceKey(String name, Object expected) throws NamingException {
        context.map.put(name, expected);
        assertEquals(expected, context.lookup(name), () -> "Lookup should correctly handle keys consisting solely of whitespace");
    }

    @ParameterizedTest(name = "lookup(''{0}'') should return ''{1}''")
    @MethodSource("provideSpecialCharKeyCases")
    @DisplayName("lookup with special characters key")
    void lookup_specialCharKey(String name, Object expected) throws NamingException {
        context.map.put(name, expected);
        assertEquals(expected, context.lookup(name), () -> "Lookup should correctly handle special characters in the key");
    }

    @ParameterizedTest(name = "lookup(''{0}'') should return integer {1}")
    @MethodSource("provideNumericStringKeyCases")
    @DisplayName("lookup with numeric string key")
    void lookup_numericStringKey(String name, Object expected) throws NamingException {
        context.map.put(name, expected);
        assertEquals(expected, context.lookup(name), () -> "Lookup should return the Integer object associated with numeric string key");
    }
}
