package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatusListenerAction_validPreconditions_Test {

    // -------------------------------------------------------------------------
    @Mock
    SaxEventInterpretationContext mockContext;

    @Mock
    Attributes mockAttributes;

    /**
     * The instance we are testing – spied so we can verify protected calls.
     */
    private StatusListenerAction action;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy before each test.
        action = spy(new StatusListenerAction());
    }

    /**
     * Provides combinations of {@code class} attribute values, the expected boolean
     * result and whether an error should be added.
     */
    private static Stream<Arguments> classAttributeProvider() {
        return Stream.of(// value,                expectedResult, errorExpected, description
        Arguments.of(null, false, true, "Missing attribute (null)"), Arguments.of("", false, true, "Empty string"), Arguments.of("   ", false, true, "Only whitespace"), Arguments.of("com.example.MyListener", true, false, "Valid non‑empty class name"), Arguments.of("  com.example.Listener  ", true, false, "Valid class name with surrounding spaces"));
    }

    @Test
    void whenClassAttributeMissing_thenReturnsFalseAndAddsError() {
        // GIVEN
        String elementName = "statusListener";
        // attributes.getValue("class") returns null (missing attribute)
        when(mockAttributes.getValue(StatusListenerAction.CLASS_ATTRIBUTE)).thenReturn(null);
        // WHEN
        boolean result = action.validPreconditions(mockContext, elementName, mockAttributes);
        // THEN
        assertFalse(result, "validPreconditions should return false when class attribute is missing");
        // Verify that a meaningful error message was added.
        verify(action).addError(argThat(msg -> msg != null && msg.contains("Missing class name for statusListener") && msg.contains(elementName)));
    }

    @Test
    void whenClassAttributePresent_thenReturnsTrueAndDoesNotAddError() {
        // GIVEN
        String elementName = "statusListener";
        // attributes.getValue("class") returns a non‑empty value.
        when(mockAttributes.getValue(StatusListenerAction.CLASS_ATTRIBUTE)).thenReturn("com.example.MyStatusListener");
        // WHEN
        boolean result = action.validPreconditions(mockContext, elementName, mockAttributes);
        // THEN
        assertTrue(result, "validPreconditions should return true when class attribute is present");
        // No error should be added.
        verify(action, never()).addError(anyString());
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("classAttributeProvider")
    void testValidPreconditions_VariousClassValues(String classValue, boolean expectedResult, boolean errorExpected, String _description) {
        // GIVEN
        String elementName = "statusListener";
        when(mockAttributes.getValue(StatusListenerAction.CLASS_ATTRIBUTE)).thenReturn(classValue);
        // WHEN
        boolean result = action.validPreconditions(mockContext, elementName, mockAttributes);
        // THEN
        assertEquals(expectedResult, result, () -> "validPreconditions should return " + expectedResult + " for class value: " + classValue);
        if (errorExpected) {
            verify(action).addError(argThat(msg -> msg != null && msg.contains("Missing class name for statusListener") && msg.contains(elementName)));
        } else {
            verify(action, never()).addError(anyString());
        }
    }

    @Test
    void whenAttributesIsNull_thenThrowsNullPointerException() {
        // GIVEN
        String elementName = "statusListener";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> action.validPreconditions(mockContext, elementName, null), "Calling validPreconditions with a null Attributes instance should throw NPE");
    }

    @Test
    void whenInterpretationContextIsNull_andClassInvalid_thenThrowsNullPointerException() {
        // GIVEN
        // class attribute is missing → triggers addError which uses interpretationContext
        when(mockAttributes.getValue(StatusListenerAction.CLASS_ATTRIBUTE)).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> action.validPreconditions(null, "statusListener", mockAttributes), "When the class attribute is invalid and interpretationContext is null, addError should cause NPE");
    }

    @Test
    void whenInterpretationContextIsNull_andClassValid_thenReturnsTrueWithoutError() {
        // GIVEN
        when(mockAttributes.getValue(StatusListenerAction.CLASS_ATTRIBUTE)).thenReturn("com.example.Listener");
        // WHEN
        boolean result = action.validPreconditions(null, "statusListener", mockAttributes);
        // THEN
        assertTrue(result, "validPreconditions should return true when class attribute is valid even if interpretationContext is null");
        verify(action, never()).addError(anyString());
    }
}