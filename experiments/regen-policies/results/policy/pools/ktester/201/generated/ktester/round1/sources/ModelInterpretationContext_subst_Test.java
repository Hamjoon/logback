package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.util.VariableSubstitutionsHelper;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_subst_Test {

    private ModelInterpretationContext micSpy;

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real Context implementation and put a property that can be substituted
        context = new ContextBase();
        context.putProperty("myKey", "myValue");
        // Instantiate the class under test and wrap it with a Mockito spy
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        micSpy = Mockito.spy(mic);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy after each test to avoid interaction bleed‑over
        micSpy = null;
        context = null;
    }

    @Test
    void subst_returnsNullAndDoesNotLog_whenInputIsNull() {
        // GIVEN
        String input = null;
        // WHEN
        String result = micSpy.subst(input);
        // THEN
        assertNull(result, "subst(null) should return null");
        verify(micSpy, never()).addInfo(anyString());
    }

    @Test
    void subst_returnsSameStringAndDoesNotLog_whenNoSubstitutionOccurs() {
        // GIVEN
        String input = "plainString";
        // WHEN
        String result = micSpy.subst(input);
        // THEN
        assertEquals(input, result, "When no substitution is needed the original string must be returned");
        verify(micSpy, never()).addInfo(anyString());
    }

    @Test
    void subst_performsSubstitutionAndLogsInfo_whenVariableIsPresent() {
        // GIVEN
        String input = "${myKey}";
        String expected = "myValue";
        // WHEN
        String result = micSpy.subst(input);
        // THEN
        assertEquals(expected, result, "Variable substitution should replace ${myKey} with its property value");
        // Verify that addInfo was called with the expected message format
        verify(micSpy, times(1)).addInfo(eq("value \"" + expected + "\" substituted for \"" + input + "\""));
    }

    /**
     * Test group: testSubst_NullHelper
     * The internal helper is deliberately set to {@code null} via reflection.
     * Calling {@code subst} with a non‑null reference must raise a
     * {@link NullPointerException} at the first line of the method.
     */
    @Test
    void subst_throwsNPE_whenHelperIsNull() throws Exception {
        // GIVEN: force the protected field variableSubstitutionsHelper to null
        Field helperField = ModelInterpretationContext.class.getDeclaredField("variableSubstitutionsHelper");
        helperField.setAccessible(true);
        helperField.set(micSpy, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> micSpy.subst("sampleValue"), "When the helper is null, subst should throw NullPointerException");
    }

    /**
     * Test group: testSubst_HelperThrowsNPE
     * A custom {@link VariableSubstitutionsHelper} implementation throws
     * {@link NullPointerException} when its {@code subst} method receives a
     * {@code null} argument. The exception must propagate unchanged.
     */
    @Test
    void subst_propagatesNPE_fromHelper_whenInputIsNull() throws Exception {
        // GIVEN: mock helper that throws NPE for null argument
        VariableSubstitutionsHelper mockHelper = mock(VariableSubstitutionsHelper.class);
        when(mockHelper.subst(null)).thenThrow(new NullPointerException("helper NPE"));
        // inject the mock via reflection
        Field helperField = ModelInterpretationContext.class.getDeclaredField("variableSubstitutionsHelper");
        helperField.setAccessible(true);
        helperField.set(micSpy, mockHelper);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> micSpy.subst(null), "The NullPointerException thrown by the helper should propagate");
    }

    /**
     * Test group: testSubst_HelperThrowsIllegalArgument
     * The stubbed helper throws {@link IllegalArgumentException} for malformed
     * variable syntax. The exception must be propagated by {@code subst}.
     */
    @Test
    void subst_propagatesIllegalArgumentException_fromHelper() throws Exception {
        // GIVEN: malformed input that the mocked helper will reject
        String malformed = "invalid${unclosed";
        VariableSubstitutionsHelper mockHelper = mock(VariableSubstitutionsHelper.class);
        when(mockHelper.subst(malformed)).thenThrow(new IllegalArgumentException("bad syntax"));
        // inject the mock
        Field helperField = ModelInterpretationContext.class.getDeclaredField("variableSubstitutionsHelper");
        helperField.setAccessible(true);
        helperField.set(micSpy, mockHelper);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> micSpy.subst(malformed), "IllegalArgumentException from the helper should be propagated");
    }

    /**
     * Test group: testSubst_HelperThrowsRuntimeException
     * The helper is mocked to throw a generic {@link RuntimeException}
     * (simulating an internal error). {@code subst} must not catch it.
     */
    @Test
    void subst_propagatesRuntimeException_fromHelper() throws Exception {
        // GIVEN: any input; the helper always throws RuntimeException
        VariableSubstitutionsHelper mockHelper = mock(VariableSubstitutionsHelper.class);
        when(mockHelper.subst(anyString())).thenThrow(new RuntimeException("boom"));
        // inject the mock
        Field helperField = ModelInterpretationContext.class.getDeclaredField("variableSubstitutionsHelper");
        helperField.setAccessible(true);
        helperField.set(micSpy, mockHelper);
        // WHEN / THEN
        assertThrows(RuntimeException.class, () -> micSpy.subst("anyValue"), "RuntimeException from the helper should propagate unchanged");
    }
}
