package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_addSubstitutionProperty_Test {

    @Mock
    Context // mocked dependency
    mockContext;

    // class under test
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test contamination
        mic = new ModelInterpretationContext(mockContext);
    }

    private static Stream<Arguments> normalCases() {
        return Stream.of(// trimming of surrounding whitespace in value
        Arguments.of("trimKey", "   valueWithSpaces   ", "valueWithSpaces"), // normal insertion without extra spaces
        Arguments.of("simpleKey", "simpleValue", "simpleValue"), // empty string as key
        Arguments.of("", "someValue", "someValue"), // empty string as value (no trimming needed)
        Arguments.of("emptyValueKey", "", ""), // value consisting only of whitespace → trimmed to empty string
        Arguments.of("spacesOnlyValue", "   \t  ", ""), // key with spaces is preserved, value trimmed
        Arguments.of("  keyWithSpaces  ", "valueWithoutSpaces", "valueWithoutSpaces"), // overriding an existing key – first insertion
        Arguments.of("overrideKey", "firstValue", "firstValue"), // overriding an existing key – second insertion (will be executed after previous test,
        // but we reset the context per test, so we simulate the second insertion here)
        Arguments.of("overrideKey", "secondValue", "secondValue"), // internal spaces in value are kept after outer trim
        Arguments.of("internalSpacesKey", "  a b  ", "a b"), // newline and tab characters are trimmed from both ends
        Arguments.of("newlineTabKey", "\n\tvalueWithNewlineAndTab\t\n", "valueWithNewlineAndTab"));
    }

    /* -------------------------------------------------------------
     *  Helper to set private fields via reflection
     * ------------------------------------------------------------- */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    void shouldIgnoreNullKey() {
        // GIVEN
        // ensure map is not empty initially
        mic.addSubstitutionProperty("initialKey", "initialValue");
        // WHEN
        mic.addSubstitutionProperty(null, "someValue");
        // THEN
        Map<String, String> props = mic.getCopyOfPropertyMap();
        // The null key should not have been added; the original entry must remain unchanged
        assertEquals(1, props.size());
        assertEquals("initialValue", props.get("initialKey"));
        assertFalse(props.containsKey(null));
    }

    @Test
    void shouldIgnoreNullValue() {
        // GIVEN
        mic.addSubstitutionProperty("initialKey", "initialValue");
        // WHEN
        mic.addSubstitutionProperty("newKey", null);
        // THEN
        Map<String, String> props = mic.getCopyOfPropertyMap();
        // No new entry should be added
        assertEquals(1, props.size());
        assertEquals("initialValue", props.get("initialKey"));
        assertFalse(props.containsKey("newKey"));
    }

    @Test
    void shouldTrimValueBeforeStoring() {
        // WHEN
        mic.addSubstitutionProperty("trimKey", "   valueWithSpaces   ");
        // THEN
        Map<String, String> props = mic.getCopyOfPropertyMap();
        assertEquals(1, props.size());
        assertEquals("valueWithSpaces", props.get("trimKey"));
    }

    @Test
    void shouldStoreKeyAndValueWhenBothNonNull() {
        // WHEN
        mic.addSubstitutionProperty("simpleKey", "simpleValue");
        // THEN
        Map<String, String> props = mic.getCopyOfPropertyMap();
        assertEquals(1, props.size());
        assertEquals("simpleValue", props.get("simpleKey"));
    }

    /* -------------------------------------------------------------
     *  Parameterised tests for the normal behaviour
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: key=''{0}'', value=''{1}'' → expected=''{2}''")
    @MethodSource("normalCases")
    void shouldHandleVariousInputs(String key, String value, String expectedStoredValue) {
        // WHEN
        mic.addSubstitutionProperty(key, value);
        // THEN
        Map<String, String> props = mic.getCopyOfPropertyMap();
        assertTrue(props.containsKey(key), "Map should contain the supplied key");
        assertEquals(expectedStoredValue, props.get(key));
    }

    /* -------------------------------------------------------------
     *  Explicit test for overriding behaviour (two sequential calls)
     * ------------------------------------------------------------- */
    @Test
    void shouldOverwriteExistingKey() {
        // GIVEN – first insertion
        mic.addSubstitutionProperty("overrideKey", "firstValue");
        Map<String, String> afterFirst = mic.getCopyOfPropertyMap();
        assertEquals("firstValue", afterFirst.get("overrideKey"));
        // WHEN – second insertion with same key
        mic.addSubstitutionProperty("overrideKey", "secondValue");
        // THEN – value is overwritten
        Map<String, String> afterSecond = mic.getCopyOfPropertyMap();
        assertEquals(1, afterSecond.size());
        assertEquals("secondValue", afterSecond.get("overrideKey"));
    }

    /* -------------------------------------------------------------
     *  Exception tests – manipulate the private propertiesMap field
     * ------------------------------------------------------------- */
    @Test
    void shouldThrowNPEWhenPropertiesMapIsNull() throws Exception {
        // GIVEN – force propertiesMap to null via reflection
        setPrivateField(mic, "propertiesMap", null);
        // WHEN / THEN – NPE expected
        assertThrows(NullPointerException.class, () -> mic.addSubstitutionProperty("someKey", "someValue"));
    }

    @Test
    void shouldThrowUnsupportedOperationWhenPropertiesMapIsUnmodifiable() throws Exception {
        // GIVEN – replace propertiesMap with an unmodifiable map
        Map<String, String> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        setPrivateField(mic, "propertiesMap", unmodifiable);
        // WHEN / THEN – UnsupportedOperationException expected
        assertThrows(UnsupportedOperationException.class, () -> mic.addSubstitutionProperty("immutableKey", "immutableValue"));
    }
}
