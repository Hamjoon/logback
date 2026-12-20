package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.util.VariableSubstitutionsHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_addSubstitutionProperty_Test {

    private ModelInterpretationContext mic;

    @Mock
    private Context mockContext;

    @Mock
    private VariableSubstitutionsHelper mockHelper;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a fresh MIC for each test.
        mic = new ModelInterpretationContext(mockContext);
        // By default inject the Mockito mock.
        injectHelper(mic, mockHelper);
    }

    /**
     * Use reflection to replace the {@code variableSubstitutionsHelper} field with a mock.
     */
    private static void injectHelper(ModelInterpretationContext mic,
                                      VariableSubstitutionsHelper helper) throws Exception {
        Field f = ModelInterpretationContext.class.getDeclaredField("variableSubstitutionsHelper");
        f.setAccessible(true);
        f.set(mic, helper);
    }

    private static Stream<Arguments> edgeCaseProvider() {
        String longKey = "k".repeat(10_000);
        String longValue = "v".repeat(10_000);
        return Stream.of(
                Arguments.of("", "emptyKeyValue"),
                Arguments.of("   ", "valueWithSpaces"),
                Arguments.of("unicode☃key", "snowmanValue"),
                Arguments.of(longKey, "a"),
                Arguments.of("longValue", longValue)
        );
    }

    @Test
    void addSubstitutionProperty_delegatesToHelper() {
        // GIVEN
        String key = "myKey";
        String value = "myValue";
        // WHEN
        mic.addSubstitutionProperty(key, value);
        // THEN
        verify(mockHelper, times(1)).addSubstitutionProperty(key, value);
    }

    @Test
    void addSubstitutionProperty_allowsNullKeyAndValue() {
        // GIVEN
        String key = null;
        String value = null;
        // WHEN
        mic.addSubstitutionProperty(key, value);
        // THEN
        verify(mockHelper, times(1)).addSubstitutionProperty(key, value);
    }

    @ParameterizedTest(name = "{index}: key=''{0}'', value=''{1}''")
    @MethodSource("edgeCaseProvider")
    void addSubstitutionProperty_edgeCases(String key, String value) throws Exception {
        // WHEN
        mic.addSubstitutionProperty(key, value);
        // THEN – verify that the helper receives exactly the same arguments.
        verify(mockHelper, times(1)).addSubstitutionProperty(key, value);
    }

    @Test
    void addSubstitutionProperty_duplicateKey_overwritesPrevious() throws Exception {
        // Use a real helper so that getProperty/subst work as in production.
        VariableSubstitutionsHelper realHelper = new VariableSubstitutionsHelper(mockContext);
        injectHelper(mic, realHelper);
        // first insertion
        mic.addSubstitutionProperty("duplicateKey", "firstValue");
        assertEquals("firstValue", mic.getProperty("duplicateKey"), "First value should be stored");
        // second insertion – should overwrite
        mic.addSubstitutionProperty("duplicateKey", "secondValue");
        assertEquals("secondValue", mic.getProperty("duplicateKey"), "Second value should overwrite the first one");
    }

    @Test
    void addSubstitutionProperty_integrationWithSubst() throws Exception {
        VariableSubstitutionsHelper realHelper = new VariableSubstitutionsHelper(mockContext);
        injectHelper(mic, realHelper);
        mic.addSubstitutionProperty("appName", "MyApp");
        String result = mic.subst("${appName}");
        assertEquals("MyApp", result, "subst should replace placeholder with stored value");
    }

    @Test
    void addSubstitutionProperty_nullValueIntegration() throws Exception {
        VariableSubstitutionsHelper realHelper = new VariableSubstitutionsHelper(mockContext);
        injectHelper(mic, realHelper);
        mic.addSubstitutionProperty("nullValueKey", null);
        // The behaviour of subst when the value is null depends on the helper implementation.
        // Logback's helper returns null, which leads to the placeholder being left unchanged.
        String result = mic.subst("${nullValueKey}");
        assertTrue(result == null || result.equals("${nullValueKey}"),
                "subst should return null or leave placeholder unchanged for null value");
    }

    @Test
    void addSubstitutionProperty_nullHelper_throwsNPE() throws Exception {
        // Explicitly clear the helper.
        injectHelper(mic, null);
        assertThrows(NullPointerException.class,
                () -> mic.addSubstitutionProperty("anyKey", "anyValue"),
                "Calling addSubstitutionProperty when helper is null must throw NPE");
    }

    @Test
    void addSubstitutionProperty_helperThrowsIllegalArgumentException() throws Exception {
        doThrow(new IllegalArgumentException("invalid key"))
                .when(mockHelper).addSubstitutionProperty(eq("invalid.key.with.dot"), anyString());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> mic.addSubstitutionProperty("invalid.key.with.dot", "anyValue"));
        assertEquals("invalid key", ex.getMessage());
    }

    @Test
    void addSubstitutionProperty_helperThrowsIllegalStateException() throws Exception {
        doThrow(new IllegalStateException("locked"))
                .when(mockHelper).addSubstitutionProperty(eq("anyKey"), eq("anyValue"));
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> mic.addSubstitutionProperty("anyKey", "anyValue"));
        assertEquals("locked", ex.getMessage());
    }

    @Test
    void addSubstitutionProperty_helperThrowsRuntimeException() throws Exception {
        doThrow(new RuntimeException("Unexpected error"))
                .when(mockHelper).addSubstitutionProperty(eq("runtimeErrorKey"), eq("runtimeErrorValue"));
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> mic.addSubstitutionProperty("runtimeErrorKey", "runtimeErrorValue"));
        assertEquals("Unexpected error", ex.getMessage());
    }

    @Test
    void addSubstitutionProperty_nullKeyFastFail() throws Exception {
        // Configure mock to throw if called – we want to ensure it is NOT called.
        doThrow(new AssertionError("Helper should not be invoked"))
                .when(mockHelper).addSubstitutionProperty(isNull(), any());
        assertThrows(NullPointerException.class,
                () -> mic.addSubstitutionProperty(null, null),
                "Null key should cause NPE before delegating to helper");
    }

    @Test
    void addSubstitutionProperty_afterHelperCleared_throwsNPE() throws Exception {
        // First use a real helper so the initial call succeeds.
        VariableSubstitutionsHelper realHelper = new VariableSubstitutionsHelper(mockContext);
        injectHelper(mic, realHelper);
        // succeeds
        mic.addSubstitutionProperty("postClearKey", "postClearValue");
        // Now clear the helper.
        injectHelper(mic, null);
        assertThrows(NullPointerException.class,
                () -> mic.addSubstitutionProperty("postClearKey", "postClearValue"),
                "After helper is cleared, subsequent calls must throw NPE");
    }
}