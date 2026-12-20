package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimestampAction_validPreconditions_Test {

    /**
     * Class under test – a spy so that we can verify protected calls.
     */
    private TimestampAction action;

    /**
     * Interpretation context required by the method – real instance built from mocks.
     */
    private SaxEventInterpretationContext interpretationContext;

    @Mock
    private Context // dependency of SaxEventInterpretationContext
    mockContext;

    @Mock
    private SaxEventInterpreter // dependency of SaxEventInterpretationContext
    mockInterpreter;

    @Mock
    private Attributes // SAX attributes supplied to the action
    attributes;

    @BeforeEach
    void setupBeforeEach() {
        // Build a fresh interpretation context for each test.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // Spy on the action so that we can verify calls to the protected addError method.
        action = spy(new TimestampAction());
    }

    @Test
    void whenKeyAttributeIsMissing_thenPreconditionsAreInvalid_andErrorIsAdded() {
        // GIVEN
        when(attributes.getValue(BaseModelAction.KEY_ATTRIBUTE)).thenReturn(null);
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd");
        // WHEN
        boolean result = action.validPreconditions(interpretationContext, "timestamp", attributes);
        // THEN
        assertFalse(result, "validPreconditions should return false when the key attribute is missing");
        verify(action).addError(contains("Attribute named [" + BaseModelAction.KEY_ATTRIBUTE + "] cannot be empty"));
    }

    @Test
    void whenDatePatternAttributeIsMissing_thenPreconditionsAreInvalid_andErrorIsAdded() {
        // GIVEN
        when(attributes.getValue(BaseModelAction.KEY_ATTRIBUTE)).thenReturn("myKey");
        // treated as empty
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("   ");
        // WHEN
        boolean result = action.validPreconditions(interpretationContext, "timestamp", attributes);
        // THEN
        assertFalse(result, "validPreconditions should return false when the datePattern attribute is missing or blank");
        verify(action).addError(contains("Attribute named [" + TimestampAction.DATE_PATTERN_ATTRIBUTE + "] cannot be empty"));
    }

    @Test
    void whenBothAttributesArePresent_thenPreconditionsAreValid_andNoErrorIsAdded() {
        // GIVEN
        when(attributes.getValue(BaseModelAction.KEY_ATTRIBUTE)).thenReturn("myKey");
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd");
        // WHEN
        boolean result = action.validPreconditions(interpretationContext, "timestamp", attributes);
        // THEN
        assertTrue(result, "validPreconditions should return true when both required attributes are supplied");
        // No error should have been reported.
        verify(action, never()).addError(anyString());
    }

    @Test
    void whenBothAttributesAreMissing_thenPreconditionsAreInvalid_andTwoErrorsAreAdded() {
        // GIVEN
        when(attributes.getValue(BaseModelAction.KEY_ATTRIBUTE)).thenReturn("");
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn(null);
        // WHEN
        boolean result = action.validPreconditions(interpretationContext, "timestamp", attributes);
        // THEN
        assertFalse(result, "validPreconditions should return false when both attributes are missing/blank");
        verify(action).addError(contains("Attribute named [" + BaseModelAction.KEY_ATTRIBUTE + "] cannot be empty"));
        verify(action).addError(contains("Attribute named [" + TimestampAction.DATE_PATTERN_ATTRIBUTE + "] cannot be empty"));
    }

    @Test
    void whenKeyAttributeIsMissing_null_thenPreconditionsAreInvalid_andErrorIsAdded() {
        when(attributes.getValue(BaseModelAction.KEY_ATTRIBUTE)).thenReturn(null);
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd");
        boolean result = action.validPreconditions(interpretationContext, "timestamp", attributes);
        assertFalse(result);
        verify(action).addError(contains("Attribute named [" + BaseModelAction.KEY_ATTRIBUTE + "] cannot be empty"));
    }

    @Test
    void whenKeyAttributeIsMissing_emptyString_thenPreconditionsAreInvalid_andErrorIsAdded() {
        when(attributes.getValue(BaseModelAction.KEY_ATTRIBUTE)).thenReturn("");
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd");
        boolean result = action.validPreconditions(interpretationContext, "timestamp", attributes);
        assertFalse(result);
        verify(action).addError(contains("Attribute named [" + BaseModelAction.KEY_ATTRIBUTE + "] cannot be empty"));
    }

    @Test
    void whenKeyAttributeIsMissing_whitespace_thenPreconditionsAreInvalid_andErrorIsAdded() {
        when(attributes.getValue(BaseModelAction.KEY_ATTRIBUTE)).thenReturn("   ");
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd");
        boolean result = action.validPreconditions(interpretationContext, "timestamp", attributes);
        assertFalse(result);
        verify(action).addError(contains("Attribute named [" + BaseModelAction.KEY_ATTRIBUTE + "] cannot be empty"));
    }

    @Test
    void whenDatePatternAttributeIsMissing_null_thenPreconditionsAreInvalid_andErrorIsAdded() {
        when(attributes.getValue(BaseModelAction.KEY_ATTRIBUTE)).thenReturn("myKey");
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn(null);
        boolean result = action.validPreconditions(interpretationContext, "timestamp", attributes);
        assertFalse(result);
        verify(action).addError(contains("Attribute named [" + TimestampAction.DATE_PATTERN_ATTRIBUTE + "] cannot be empty"));
    }

    @Test
    void whenDatePatternAttributeIsMissing_emptyString_thenPreconditionsAreInvalid_andErrorIsAdded() {
        when(attributes.getValue(BaseModelAction.KEY_ATTRIBUTE)).thenReturn("myKey");
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("");
        boolean result = action.validPreconditions(interpretationContext, "timestamp", attributes);
        assertFalse(result);
        verify(action).addError(contains("Attribute named [" + TimestampAction.DATE_PATTERN_ATTRIBUTE + "] cannot be empty"));
    }

    @Test
    void whenDatePatternAttributeIsMissing_whitespace_thenPreconditionsAreInvalid_andErrorIsAdded() {
        when(attributes.getValue(BaseModelAction.KEY_ATTRIBUTE)).thenReturn("myKey");
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("   ");
        boolean result = action.validPreconditions(interpretationContext, "timestamp", attributes);
        assertFalse(result);
        verify(action).addError(contains("Attribute named [" + TimestampAction.DATE_PATTERN_ATTRIBUTE + "] cannot be empty"));
    }

    @Test
    void whenNameIsNull_thenPreconditionsAreValid_andNoErrorIsAdded() {
        when(attributes.getValue(BaseModelAction.KEY_ATTRIBUTE)).thenReturn("myKey");
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd");
        boolean result = action.validPreconditions(interpretationContext, null, attributes);
        assertTrue(result);
        verify(action, never()).addError(anyString());
    }

    @Test
    void whenInterpretationContextIsNull_thenPreconditionsAreValid_andNoErrorIsAdded() {
        when(attributes.getValue(BaseModelAction.KEY_ATTRIBUTE)).thenReturn("myKey");
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd");
        boolean result = action.validPreconditions(null, "timestamp", attributes);
        assertTrue(result);
        verify(action, never()).addError(anyString());
    }

    @Test
    void whenExtraIrrelevantAttributesArePresent_thenPreconditionsAreValid() {
        when(attributes.getValue(BaseModelAction.KEY_ATTRIBUTE)).thenReturn("myKey");
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd");
        // The action ignores any other attributes, e.g., "timeReference".
        when(attributes.getValue(TimestampAction.TIME_REFERENCE_ATTRIBUTE)).thenReturn("epoch");
        boolean result = action.validPreconditions(interpretationContext, "timestamp", attributes);
        assertTrue(result);
        verify(action, never()).addError(anyString());
    }

    @Test
    void whenAttributesContainSurroundingWhitespace_thenPreconditionsAreValid() {
        when(attributes.getValue(BaseModelAction.KEY_ATTRIBUTE)).thenReturn("  myKey  ");
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("  yyyy-MM-dd  ");
        boolean result = action.validPreconditions(interpretationContext, "timestamp", attributes);
        assertTrue(result);
        verify(action, never()).addError(anyString());
    }

    @Test
    void whenAttributesContainLiteralStringNull_thenPreconditionsAreValid() {
        when(attributes.getValue(BaseModelAction.KEY_ATTRIBUTE)).thenReturn("null");
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("null");
        boolean result = action.validPreconditions(interpretationContext, "timestamp", attributes);
        assertTrue(result);
        verify(action, never()).addError(anyString());
    }

    @Test
    void whenAttributesIsNull_thenNullPointerExceptionIsThrown() {
        assertThrows(NullPointerException.class, () -> action.validPreconditions(interpretationContext, "timestamp", null));
    }

    @Test
    void whenAttributesGetValueThrowsIllegalArgumentException_thenExceptionPropagates() {
        when(attributes.getValue(BaseModelAction.KEY_ATTRIBUTE)).thenThrow(new IllegalArgumentException("boom"));
        // datePattern won't be accessed because the exception occurs first.
        assertThrows(IllegalArgumentException.class, () -> action.validPreconditions(interpretationContext, "timestamp", attributes));
    }

    @Test
    void whenAttributesGetValueThrowsIllegalStateExceptionOnDatePattern_thenExceptionPropagates() {
        when(attributes.getValue(BaseModelAction.KEY_ATTRIBUTE)).thenReturn("myKey");
        when(attributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenThrow(new IllegalStateException("state boom"));
        assertThrows(IllegalStateException.class, () -> action.validPreconditions(interpretationContext, "timestamp", attributes));
    }
}
