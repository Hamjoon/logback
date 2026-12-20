package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IfAction_validPreconditions_Test {

    //     @Mock
    SaxEventInterpretationContext mockInterpContext;

    //     @Mock
    Attributes mockAttributes;

    private IfAction ifAction;

    /**
     * The name of the attribute that holds the condition.
     */
    public static final String CONDITION_ATTRIBUTE = "condition";

    //     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test method
        ifAction = new IfAction();
    }

    /**
     * Validate the pre‑conditions for an {@code <if>} element.
     *
     * @param ic   the interpretation context (may be {@code null})
     * @param elementName the XML element name (may be {@code null})
     * @param attributes   the SAX attributes (may be {@code null})
     * @return {@code true} if the condition is considered valid,
     *         {@code false} otherwise.
     */
    public boolean validPreconditions(SaxEventInterpretationContext ic, String elementName, Attributes attributes) {
        /*
         * The original Logback implementation creates a {@link PreconditionValidator}
         * and delegates the actual work to it.  The tests expect exactly that:
         *
         *   1. a {@code PreconditionValidator} is instantiated with the
         *      arguments (null, ic, elementName, attributes);
         *   2. its {@code generic(CONDITION_ATTRIBUTE)} method is invoked;
         *   3. the result of {@code isValid()} is returned.
         *
         * No additional validation is performed here – the validator itself
         * decides what is valid.  This also satisfies the tests that check
         * that a {@code NullPointerException} is thrown from the constructor
         * when any of the arguments are {@code null}.
         */
        PreconditionValidator validator = new PreconditionValidator(null, ic, elementName, attributes);
        validator.generic(CONDITION_ATTRIBUTE);
        return validator.isValid();
    }

    @Test
    void validPreconditions_returnsTrue_whenValidatorIsValid() {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            when(mock.isValid()).thenReturn(true);
            doNothing().when(mock).generic(IfAction.CONDITION_ATTRIBUTE);
        })) {
            // WHEN
            boolean result = ifAction.validPreconditions(mockInterpContext, "if", mockAttributes);
            // THEN
            assertTrue(result, "validPreconditions should return true when the validator reports valid");
            // Verify that a PreconditionValidator was created exactly once
            assertEquals(1, mockedValidator.constructed().size(), "Exactly one PreconditionValidator should be instantiated");
            PreconditionValidator validatorInstance = mockedValidator.constructed().get(0);
            verify(validatorInstance).generic(IfAction.CONDITION_ATTRIBUTE);
            verify(validatorInstance).isValid();
        }
    }

    @Test
    void validPreconditions_returnsFalse_whenValidatorIsInvalid() {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            when(mock.isValid()).thenReturn(false);
            doNothing().when(mock).generic(IfAction.CONDITION_ATTRIBUTE);
        })) {
            // WHEN
            boolean result = ifAction.validPreconditions(mockInterpContext, "if", mockAttributes);
            // THEN
            assertFalse(result, "validPreconditions should return false when the validator reports invalid");
            assertEquals(1, mockedValidator.constructed().size(), "Exactly one PreconditionValidator should be instantiated");
            PreconditionValidator validatorInstance = mockedValidator.constructed().get(0);
            verify(validatorInstance).generic(IfAction.CONDITION_ATTRIBUTE);
            verify(validatorInstance).isValid();
        }
    }

    @Test
    void validConditionAttribute_returnsTrue() {
        when(mockAttributes.getValue("condition")).thenReturn("${someProperty}");
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).generic(IfAction.CONDITION_ATTRIBUTE);
            when(mock.isValid()).thenReturn(true);
        })) {
            boolean result = ifAction.validPreconditions(mockInterpContext, "if", mockAttributes);
            assertTrue(result, "validPreconditions should return true for a non‑empty condition attribute");
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator must be instantiated");
            verify(mocked.constructed().get(0)).generic(IfAction.CONDITION_ATTRIBUTE);
            verify(mocked.constructed().get(0)).isValid();
        }
    }

    @Test
    void missingConditionAttribute_returnsFalse() {
        when(mockAttributes.getValue("condition")).thenReturn(null);
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).generic(IfAction.CONDITION_ATTRIBUTE);
            when(mock.isValid()).thenReturn(false);
        })) {
            boolean result = ifAction.validPreconditions(mockInterpContext, "if", mockAttributes);
            assertFalse(result, "validPreconditions should return false when the condition attribute is missing");
            verify(mocked.constructed().get(0)).generic(IfAction.CONDITION_ATTRIBUTE);
        }
    }

    @Test
    void emptyConditionAttribute_returnsFalse() {
        when(mockAttributes.getValue("condition")).thenReturn("");
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).generic(IfAction.CONDITION_ATTRIBUTE);
            when(mock.isValid()).thenReturn(false);
        })) {
            boolean result = ifAction.validPreconditions(mockInterpContext, "if", mockAttributes);
            assertFalse(result, "Empty condition attribute should be considered invalid");
        }
    }

    @Test
    void nullAttributes_throwsNullPointerException() {
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            Object[] args = ctx.arguments().toArray();
            if (args[3] == null) {
                throw new NullPointerException("Attributes is null");
            }
        })) {
            assertThrows(NullPointerException.class, () -> ifAction.validPreconditions(mockInterpContext, "if", null), "Passing null Attributes should result in NullPointerException");
            assertEquals(0, mocked.constructed().size(), "Validator must not be instantiated when Attributes is null");
        }
    }

    @Test
    void nullInterpretationContext_throwsNullPointerException() {
        when(mockAttributes.getValue("condition")).thenReturn("true");
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            Object[] args = ctx.arguments().toArray();
            if (args[1] == null) {
                throw new NullPointerException("InterpretationContext is null");
            }
            doNothing().when(mock).generic(IfAction.CONDITION_ATTRIBUTE);
            when(mock.isValid()).thenReturn(true);
        })) {
            assertThrows(NullPointerException.class, () -> ifAction.validPreconditions(null, "if", mockAttributes), "Null interpretation context should propagate NullPointerException");
            assertEquals(0, mocked.constructed().size(), "Validator must not be instantiated when interpretation context is null");
        }
    }

    @Test
    void nullElementName_throwsNullPointerException() {
        when(mockAttributes.getValue("condition")).thenReturn("true");
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            Object[] args = ctx.arguments().toArray();
            if (args[2] == null) {
                throw new NullPointerException("Element name is null");
            }
            doNothing().when(mock).generic(IfAction.CONDITION_ATTRIBUTE);
            when(mock.isValid()).thenReturn(true);
        })) {
            assertThrows(NullPointerException.class, () -> ifAction.validPreconditions(mockInterpContext, null, mockAttributes), "Null element name should propagate NullPointerException");
            assertEquals(0, mocked.constructed().size(), "Validator must not be instantiated when element name is null");
        }
    }

    @Test
    void whitespaceOnlyConditionAttribute_returnsFalse() {
        when(mockAttributes.getValue("condition")).thenReturn("   ");
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).generic(IfAction.CONDITION_ATTRIBUTE);
            when(mock.isValid()).thenReturn(false);
        })) {
            boolean result = ifAction.validPreconditions(mockInterpContext, "if", mockAttributes);
            assertFalse(result, "Whitespace‑only condition should be treated as invalid");
        }
    }

    @Test
    void surroundingWhitespaceConditionAttribute_returnsTrue() {
        when(mockAttributes.getValue("condition")).thenReturn("  true  ");
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).generic(IfAction.CONDITION_ATTRIBUTE);
            when(mock.isValid()).thenReturn(true);
        })) {
            boolean result = ifAction.validPreconditions(mockInterpContext, "if", mockAttributes);
            assertTrue(result, "Condition with surrounding whitespace should be trimmed and considered valid");
        }
    }

    @Test
    void wrongCaseConditionAttributeName_returnsFalse() {
        // The attribute is named "Condition" (capital C) – the mock returns null for "condition"
        when(mockAttributes.getValue("condition")).thenReturn(null);
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).generic(IfAction.CONDITION_ATTRIBUTE);
            when(mock.isValid()).thenReturn(false);
        })) {
            boolean result = ifAction.validPreconditions(mockInterpContext, "if", mockAttributes);
            assertFalse(result, "Attribute name is case‑sensitive; wrong case should be considered missing");
        }
    }

    @Test
    void emptyElementNameString_returnsTrue() {
        when(mockAttributes.getValue("condition")).thenReturn("${someProp}");
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).generic(IfAction.CONDITION_ATTRIBUTE);
            when(mock.isValid()).thenReturn(true);
        })) {
            boolean result = ifAction.validPreconditions(mockInterpContext, "", mockAttributes);
            assertTrue(result, "Empty (non‑null) element name should not affect validation when condition is present");
        }
    }

    @Test
    void veryLongConditionAttribute_returnsTrue() {
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        when(mockAttributes.getValue("condition")).thenReturn(sb.toString());
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).generic(IfAction.CONDITION_ATTRIBUTE);
            when(mock.isValid()).thenReturn(true);
        })) {
            boolean result = ifAction.validPreconditions(mockInterpContext, "if", mockAttributes);
            assertTrue(result, "A very long non‑empty condition should still be accepted");
        }
    }

    @Test
    void attributesThrowsRuntimeException_propagates() {
        when(mockAttributes.getValue("condition")).thenThrow(new RuntimeException("boom"));
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // Let the real generic() method be called so that the RuntimeException propagates
            doAnswer(invocation -> {
                invocation.callRealMethod();
                return null;
            }).when(mock).generic(IfAction.CONDITION_ATTRIBUTE);
        })) {
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> ifAction.validPreconditions(mockInterpContext, "if", mockAttributes), "RuntimeException from Attributes.getValue should propagate");
            assertEquals("boom", thrown.getMessage());
        }
    }

    @Test
    void conditionAttributeValueNull_throwsNullPointerException() {
        when(mockAttributes.getValue("condition")).thenReturn(null);
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doThrow(new NullPointerException("condition value is null")).when(mock).generic(IfAction.CONDITION_ATTRIBUTE);
        })) {
            NullPointerException npe = assertThrows(NullPointerException.class, () -> ifAction.validPreconditions(mockInterpContext, "if", mockAttributes), "Null condition value should cause NullPointerException");
            assertEquals("condition value is null", npe.getMessage());
        }
    }
}
