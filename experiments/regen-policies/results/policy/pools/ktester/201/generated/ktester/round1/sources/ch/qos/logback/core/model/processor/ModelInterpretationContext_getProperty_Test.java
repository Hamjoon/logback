package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.util.VariableSubstitutionsHelper;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getProperty_Test {

    private Context context;

    private ModelInterpretationContext mic;

    /**
     * The original {@code ModelInterpretationContext} does not expose a public
     * constructor that accepts a {@link Context} in the source snippet.
     * For the purpose of the test we create a thin subclass that simply
     * forwards the context to the protected constructor of {@code ContextAwareBase}
     * and also initialises the {@code VariableSubstitutionsHelper} field.
     */
    private static class ModelInterpretContextWithPublicCtor extends ModelInterpretationContext {

        ModelInterpretContextWithPublicCtor(Context ctx) {
            // Use the existing constructor that accepts a Context
            super(ctx);
            // The superclass already stores the context, but we keep the call for clarity
            setContext(ctx);
            // Initialise the internal helper – the real class does this in its own ctor.
            // Here we mimic the default behaviour by creating a fresh helper instance.
            try {
                Field f = ModelInterpretationContext.class.getDeclaredField("variableSubstitutionsHelper");
                f.setAccessible(true);
                f.set(this, new VariableSubstitutionsHelper(ctx));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a real Context implementation – ContextBase is the standard concrete class
        context = new ContextBase();
        mic = new ModelInterpretationContext(context);
        // Populate the substitution map that backs getProperty()
        mic.addSubstitutionProperty("knownKey", "knownValue");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern clean
        mic = null;
        context = null;
    }

    private static Stream<Arguments> provideAddedProperties() {
        return Stream.of(Arguments.of("newKey", "newValue"), Arguments.of("caseKey", "value1"), Arguments.of("key!@#", "special"), Arguments.of("emptyValueKey", ""), Arguments.of("12345", "numericKey"));
    }

    /**
     * Uses reflection to replace the {@code variableSubstitutionsHelper} field
     * inside {@link ModelInterpretationContext}. This is required for the
     * edge‑case tests that need to inject a mock or null value.
     */
    private static void setVariableSubstitutionsHelper(ModelInterpretationContext mic, VariableSubstitutionsHelper helper) throws Exception {
        Field f = ModelInterpretationContext.class.getDeclaredField("variableSubstitutionsHelper");
        f.setAccessible(true);
        f.set(mic, helper);
    }

    @Test
    void getProperty_returnsValueWhenKeyExists() {
        // given – the key/value pair was added in @BeforeEach
        // when
        String result = mic.getProperty("knownKey");
        // then
        assertEquals("knownValue", result, "getProperty should return the value associated with the key");
    }

    @Test
    void getProperty_returnsNullWhenKeyDoesNotExist() {
        // when
        String result = mic.getProperty("unknownKey");
        // then
        assertNull(result, "getProperty should return null for a key that has not been defined");
    }

    @Test
    void getProperty_returnsNullWhenKeyIsEmptyString() {
        assertNull(mic.getProperty(""), "An empty string key is treated as non‑existent and should return null");
    }

    @Test
    void getProperty_throwsNPEWhenKeyIsNull() {
        assertThrows(NullPointerException.class, () -> mic.getProperty(null), "Passing a null key should result in NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Tests after adding substitution properties (second group)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] key=''{0}'' → expected=''{1}''")
    @MethodSource("provideAddedProperties")
    void getProperty_afterAddingSubstitutionProperties(String key, String expected) {
        // Arrange: add the property before invoking getProperty
        mic.addSubstitutionProperty(key, expected);
        // Act
        String actual = mic.getProperty(key);
        // Assert
        assertEquals(expected, actual, () -> "After adding property [" + key + "] the retrieved value should match");
    }

    @Test
    void getProperty_caseSensitiveKey() {
        mic.addSubstitutionProperty("caseKey", "value1");
        assertEquals("value1", mic.getProperty("caseKey"), "Exact case must match");
        assertNull(mic.getProperty("CASEKEY"), "Different case should not match and return null");
    }

    @Test
    void getProperty_keyWithLeadingWhitespaceDoesNotMatch() {
        mic.addSubstitutionProperty("CASEKEY", "someValue");
        assertNull(mic.getProperty(" CASEKEY"), "Leading whitespace should prevent a match and return null");
    }

    @Test
    void getProperty_duplicateKeyOverwritesEarlierValue() {
        mic.addSubstitutionProperty("duplicateKey", "first");
        mic.addSubstitutionProperty("duplicateKey", "second");
        assertEquals("second", mic.getProperty("duplicateKey"), "The later value should overwrite the earlier one");
    }

    /* -------------------------------------------------------------
     *  Helper edge cases (third group)
     * ------------------------------------------------------------- */
    @Test
    void getProperty_throwsNPEWhenHelperIsNull() throws Exception {
        // Simulate a mis‑initialised context by null‑ing the helper via reflection
        setVariableSubstitutionsHelper(mic, null);
        assertThrows(NullPointerException.class, () -> mic.getProperty("anyKey"), "If VariableSubstitutionsHelper is null, getProperty should throw NPE");
    }

    @Test
    void getProperty_propagatesIllegalArgumentExceptionFromHelper() throws Exception {
        VariableSubstitutionsHelper mockHelper = mock(VariableSubstitutionsHelper.class);
        when(mockHelper.getProperty("invalid\u0000key")).thenThrow(new IllegalArgumentException("Invalid key"));
        setVariableSubstitutionsHelper(mic, mockHelper);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> mic.getProperty("invalid\u0000key"), "IllegalArgumentException from the helper must propagate");
        assertEquals("Invalid key", ex.getMessage());
    }

    @Test
    void getProperty_propagatesRuntimeExceptionFromHelper() throws Exception {
        VariableSubstitutionsHelper mockHelper = mock(VariableSubstitutionsHelper.class);
        when(mockHelper.getProperty("triggerException")).thenThrow(new RuntimeException("Unexpected error"));
        setVariableSubstitutionsHelper(mic, mockHelper);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> mic.getProperty("triggerException"), "RuntimeException from the helper must propagate");
        assertEquals("Unexpected error", ex.getMessage());
    }
}
