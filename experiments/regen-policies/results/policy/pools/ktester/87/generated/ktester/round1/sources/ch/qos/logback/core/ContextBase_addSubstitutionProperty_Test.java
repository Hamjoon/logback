import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

class ContextBase_addSubstitutionProperty_Test {

//     private ContextBase context;

    /**
     * Helper holder for a single test scenario.
     */
    private static class TestScenario {

        /**
         * Ordered list of key/value pairs to feed into {@code addSubstitutionProperty}.
         */
        final List<Map.Entry<String, String>> inputs = new ArrayList<>();

        /**
         * Expected content of the property map after all inputs have been processed.
         */
        final Map<String, String> expected = new LinkedHashMap<>();

        /**
         * Human‑readable description (used only for debugging).
         */
        final String description;

        TestScenario(String description) {
            this.description = description;
        }

        TestScenario addInput(String key, String value) {
            inputs.add(new AbstractMap.SimpleEntry<>(key, value));
            return this;
        }

        TestScenario expect(String key, String value) {
            expected.put(key, value);
            return this;
        }

        TestScenario expectAllEmpty() {
            // No‑op – the expected map is already empty.
            return this;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initializes the internal maps.
//         context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the context is cleared after each test (not strictly required,
        // but keeps the test class tidy if more tests are added later).
        context = null;
    }

    /**
     * Provides the test scenarios for the first group.
     */
    private static Stream<Arguments> addSubstitutionPropertyProvider() {
        List<TestScenario> scenarios = new ArrayList<>();
        // 1. null key
        scenarios.add(new TestScenario("null key is ignored").addInput(null, "someValue").expectAllEmpty());
        // 2. null value
        scenarios.add(new TestScenario("null value is ignored").addInput("someKey", null).expectAllEmpty());
        // 3. both null
        scenarios.add(new TestScenario("both parameters null").addInput(null, null).expectAllEmpty());
        // 4. trim spaces
        scenarios.add(new TestScenario("value with surrounding spaces is trimmed").addInput("trimKey", "   value with spaces   ").expect("trimKey", "value with spaces"));
        // 5. no trimming needed
        scenarios.add(new TestScenario("value without surrounding spaces stays unchanged").addInput("noTrimKey", "nospace").expect("noTrimKey", "nospace"));
        // 6. value becomes empty after trim
        scenarios.add(new TestScenario("value consisting only of spaces becomes empty string").addInput("emptyAfterTrim", "     ").expect("emptyAfterTrim", ""));
        // 7. overwrite existing key
        scenarios.add(new TestScenario("second insertion overwrites first").addInput("overwriteKey", "first").addInput("overwriteKey", "second").expect("overwriteKey", "second"));
        return scenarios.stream().map(s -> Arguments.of(s.inputs, s.expected, s.description));
    }

    private static Stream<Arguments> addSubstitutionPropertyAdditionalProvider() {
        List<TestScenario> scenarios = new ArrayList<>();
        // Empty string as key
        scenarios.add(new TestScenario("empty string key is allowed").addInput("", "someValue").expect("", "someValue"));
        // Key with spaces (key stored as‑is, value trimmed)
        scenarios.add(new TestScenario("key with surrounding spaces is stored unchanged, value trimmed").addInput(" keyWithSpaces ", " valueWithSpaces ").expect(" keyWithSpaces ", "valueWithSpaces"));
        // Empty string value
        scenarios.add(new TestScenario("empty string value stays empty").addInput("emptyValueKey", "").expect("emptyValueKey", ""));
        // Value containing internal spaces
        scenarios.add(new TestScenario("internal spaces in value are preserved").addInput("internalSpacesKey", "a b c").expect("internalSpacesKey", "a b c"));
        // Multiple distinct keys in sequence
        scenarios.add(new TestScenario("several distinct keys added sequentially").addInput("firstKey", "firstValue").addInput("secondKey", "secondValue").addInput("thirdKey", "   thirdValueWithSpaces   ").expect("firstKey", "firstValue").expect("secondKey", "secondValue").expect("thirdKey", "thirdValueWithSpaces"));
        // Case‑sensitive keys
        scenarios.add(new TestScenario("keys are case‑sensitive").addInput("CaseSensitiveKey", "value1").addInput("casesensitivekey", "value2").expect("CaseSensitiveKey", "value1").expect("casesensitivekey", "value2"));
        return scenarios.stream().map(s -> Arguments.of(s.inputs, s.expected, s.description));
    }

    /**
     * Adds an expectation that the map stays empty.
     */
    private static TestScenario expectAllEmpty(TestScenario scenario) {
        // No entries added to the expected map => it stays empty.
        return scenario;
    }

    @Test
    void addSubstitutionProperty_nullKeyOrValue_isIgnored() {
        // Given an empty context
        assertTrue(context.getCopyOfPropertyMap().isEmpty(), "Property map should start empty");
        // When key is null
        context.addSubstitutionProperty(null, "someValue");
        // Then map is still empty
        assertTrue(context.getCopyOfPropertyMap().isEmpty(), "Null key should be ignored");
        // When value is null
        context.addSubstitutionProperty("someKey", null);
        // Then map is still empty
        assertTrue(context.getCopyOfPropertyMap().isEmpty(), "Null value should be ignored");
    }

    @Test
    void addSubstitutionProperty_trimsValue_beforeStoring() {
        // When a value with leading/trailing spaces is added
        context.addSubstitutionProperty("key", "   valueWithSpaces   ");
        // Then the stored value is trimmed
        String stored = context.getProperty("key");
        assertNotNull(stored, "Property should be present");
        assertEquals("valueWithSpaces", stored, "Value should be trimmed of surrounding whitespace");
    }

    @Test
    void addSubstitutionProperty_normalInsertion_storesKeyAndValue() {
        // When a normal key/value pair is added
        context.addSubstitutionProperty("myKey", "myValue");
        // Then it can be retrieved via getProperty
        assertEquals("myValue", context.getProperty("myKey"));
        // And the internal map reflects the entry
        assertTrue(context.getCopyOfPropertyMap().containsKey("myKey"));
        assertEquals("myValue", context.getCopyOfPropertyMap().get("myKey"));
    }

    @Test
    void addSubstitutionProperty_overwritesExistingKey() {
        // Given an existing entry
        context.addSubstitutionProperty("dupKey", "firstValue");
        assertEquals("firstValue", context.getProperty("dupKey"));
        // When the same key is added with a different value
        context.addSubstitutionProperty("dupKey", "secondValue");
        // Then the value is replaced
        assertEquals("secondValue", context.getProperty("dupKey"));
        assertEquals("secondValue", context.getCopyOfPropertyMap().get("dupKey"));
    }

    /**
     * Executes the scenarios defined in {@link #addSubstitutionPropertyProvider()}.
     *
     * @param inputs
     * 		ordered list of key/value pairs to feed into the method
     * @param expectedMap
     * 		map that should be present after processing all inputs
     * @param description
     * 		test description (used only for readability)
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("addSubstitutionPropertyProvider")
    void addSubstitutionProperty_parameterized(List<Map.Entry<String, String>> inputs, Map<String, String> expectedMap, String description) {
        // Apply each input sequentially
        for (Map.Entry<String, String> e : inputs) {
            context.addSubstitutionProperty(e.getKey(), e.getValue());
        }
        // Verify the internal property map matches the expectation
        Map<String, String> actual = context.getCopyOfPropertyMap();
        assertEquals(expectedMap, actual, "Property map does not match expected state");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("addSubstitutionPropertyAdditionalProvider")
    void addSubstitutionProperty_additional_parameterized(List<Map.Entry<String, String>> inputs, Map<String, String> expectedMap, String description) {
        // Apply each input sequentially
        for (Map.Entry<String, String> e : inputs) {
            context.addSubstitutionProperty(e.getKey(), e.getValue());
        }
        // Verify the internal property map matches the expectation
        Map<String, String> actual = context.getCopyOfPropertyMap();
        assertEquals(expectedMap, actual, "Property map does not match expected state");
    }
}