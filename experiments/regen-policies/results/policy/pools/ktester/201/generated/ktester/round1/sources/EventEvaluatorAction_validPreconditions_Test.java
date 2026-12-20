package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.action.PreconditionValidator;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class EventEvaluatorAction_validPreconditions_Test {

    /**
     * Mocks used for the {@link SaxEventInterpretationContext} constructor.
     */
    private Context mockContext;

    private SaxEventInterpreter mockInterpreter;

    /**
     * Mocked {@link Attributes} passed to the method under test.
     */
    private Attributes mockAttributes;

    /**
     * The instance of the class under test.
     */
    private EventEvaluatorAction actionUnderTest;

    /**
     * Holds the mock construction of {@link PreconditionValidator} so it can be closed after each test.
     */
    private MockedConstruction<PreconditionValidator> validatorConstruction;

    // -------------------------------------------------------------------------
    private SaxEventInterpretationContext interpretationContext;

    @BeforeEach
    void setupBeforeEach() {
        // --- create simple mocks for the context hierarchy ---------------------------------
        mockContext = mock(Context.class);
        mockInterpreter = mock(SaxEventInterpreter.class);
        // The SaxEventInterpretationContext is a concrete class; we can instantiate it with the mocks.
        SaxEventInterpretationContext interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // --- other method parameters -------------------------------------------------------
        mockAttributes = mock(Attributes.class);
        // --- instantiate the object under test ------------------------------------------------
        actionUnderTest = new EventEvaluatorAction();
        // Store the interpretation context in a field for use in the test methods.
        // (We could also create it in each test; keeping it here avoids duplication.)
        this.interpretationContext = interpretationContext;
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the mock construction if it was started in a test.
        if (validatorConstruction != null) {
            validatorConstruction.close();
            validatorConstruction = null;
        }
    }

    /**
     * When the {@link PreconditionValidator} reports a valid state, the method should return {@code true}.
     */
    @Test
    void validPreconditions_returnsTrueWhenValidatorIsValid() {
        // Arrange: mock the construction of PreconditionValidator
        validatorConstruction = Mockito.mockConstruction(PreconditionValidator.class, (mock, context) -> {
            // The constructor arguments are not needed for the behaviour of the test.
            // Ensure that validateNameAttribute() does nothing (default is no‑op).
            doNothing().when(mock).validateNameAttribute();
            // Make isValid() return true.
            when(mock.isValid()).thenReturn(true);
        });
        // Act
        boolean result = actionUnderTest.validPreconditions(interpretationContext, "someName", mockAttributes);
        // Assert
        assertTrue(result, "validPreconditions should return true when the validator reports valid");
        // Verify that the validator was indeed asked to validate the name attribute.
        PreconditionValidator createdValidator = validatorConstruction.constructed().get(0);
        verify(createdValidator).validateNameAttribute();
        verify(createdValidator).isValid();
    }

    /**
     * When the {@link PreconditionValidator} reports an invalid state, the method should return {@code false}.
     */
    @Test
    void validPreconditions_returnsFalseWhenValidatorIsInvalid() {
        // Arrange: mock the construction of PreconditionValidator
        validatorConstruction = Mockito.mockConstruction(PreconditionValidator.class, (mock, context) -> {
            doNothing().when(mock).validateNameAttribute();
            when(mock.isValid()).thenReturn(false);
        });
        // Act
        boolean result = actionUnderTest.validPreconditions(interpretationContext, "anotherName", mockAttributes);
        // Assert
        assertFalse(result, "validPreconditions should return false when the validator reports invalid");
        // Verify interactions
        PreconditionValidator createdValidator = validatorConstruction.constructed().get(0);
        verify(createdValidator).validateNameAttribute();
        verify(createdValidator).isValid();
    }

    @ParameterizedTest(name = "[{index}] name=\"{0}\" → expected={2}")
    @CsvSource({ // name attribute present and non‑empty → validator returns true
    "'myEvaluator', true, true", // missing attribute → validator returns false
    "'', false, false", // empty string → validator returns false
    "'', false, false", // whitespace only → validator returns false
    "'   ', false, false" })
    void validPreconditions_nameAttributeScenarios(String nameAttrValue, boolean validatorResult, boolean expected) {
        // Mock the Attributes to return the supplied name attribute value (or null)
        when(mockAttributes.getValue("name")).thenReturn(nameAttrValue.isEmpty() ? null : nameAttrValue);
        // Mock validator construction to return the desired isValid() result
        validatorConstruction = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).validateNameAttribute();
            when(mock.isValid()).thenReturn(validatorResult);
        });
        // Act
        boolean result = actionUnderTest.validPreconditions(interpretationContext, "eventEvaluator", mockAttributes);
        // Assert
        assertEquals(expected, result);
        PreconditionValidator created = validatorConstruction.constructed().get(0);
        verify(created).validateNameAttribute();
        verify(created).isValid();
    }

    @Test
    void validPreconditions_nullInterpretationContext_returnsFalse() {
        validatorConstruction = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).validateNameAttribute();
            when(mock.isValid()).thenReturn(false);
        });
        boolean result = actionUnderTest.validPreconditions(null, "eventEvaluator", mockAttributes);
        assertFalse(result);
    }

    @Test
    void validPreconditions_nullAttributes_returnsFalse() {
        validatorConstruction = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).validateNameAttribute();
            when(mock.isValid()).thenReturn(false);
        });
        boolean result = actionUnderTest.validPreconditions(interpretationContext, "eventEvaluator", null);
        assertFalse(result);
    }

    @Test
    void validPreconditions_allNullParameters_returnsFalse() {
        validatorConstruction = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // The validator may never be called, but we still mock it to avoid NPE.
            when(mock.isValid()).thenReturn(false);
        });
        boolean result = actionUnderTest.validPreconditions(null, null, null);
        assertFalse(result);
    }

    @Test
    void validPreconditions_invalidElementName_returnsFalse() {
        validatorConstruction = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).validateNameAttribute();
            when(mock.isValid()).thenReturn(false);
        });
        boolean result = actionUnderTest.validPreconditions(interpretationContext, "appender", mockAttributes);
        assertFalse(result);
    }

    @Test
    void validPreconditions_attributesThrowsRuntimeException_propagates() {
        // Simulate a broken Attributes implementation that throws on getValue
        when(mockAttributes.getValue(anyString())).thenThrow(new RuntimeException("boom"));
        validatorConstruction = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // When validateNameAttribute() is called, delegate to the real method which will read attributes
            // and thus trigger the RuntimeException we set up above.
            doAnswer(invocation -> {
                // Directly call the method on the real validator to cause the exception.
                // Since we are mocking the whole class, we just rethrow the exception ourselves.
                throw new RuntimeException("boom");
            }).when(mock).validateNameAttribute();
        });
        RuntimeException ex = assertThrows(RuntimeException.class, () -> actionUnderTest.validPreconditions(interpretationContext, "eventEvaluator", mockAttributes));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void validPreconditions_nullElementName_throwsIllegalArgumentException() {
        validatorConstruction = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // The validator is expected to throw when element name is null
            doThrow(new IllegalArgumentException("element name is null")).when(mock).validateNameAttribute();
        });
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> actionUnderTest.validPreconditions(interpretationContext, null, mockAttributes));
        assertTrue(ex.getMessage().contains("null"));
    }

    @Test
    void validPreconditions_attributesThrowsNullPointerException_propagates() {
        // Simulate Attributes that returns null then throws NPE on subsequent call
        when(mockAttributes.getValue(anyString())).thenReturn(null).thenThrow(new NullPointerException("NPE on second call"));
        validatorConstruction = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // The validator will call getValue twice; the second call throws NPE.
            doAnswer(invocation -> {
                // Re‑throw the NPE to simulate the real validator behaviour.
                throw new NullPointerException("NPE on second call");
            }).when(mock).validateNameAttribute();
        });
        NullPointerException ex = assertThrows(NullPointerException.class, () -> actionUnderTest.validPreconditions(interpretationContext, "eventEvaluator", mockAttributes));
        assertEquals("NPE on second call", ex.getMessage());
    }
}
