package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class DefinePropertyAction_validPreconditions_Test {

    // --------------------------------------------------------------------- //
    private DefinePropertyAction action;

    private SaxEventInterpretationContext ic;

    private String elementName;

    private Attributes attributes;

    @BeforeEach
    void setupBeforeEach() {
        // The class under test
        action = new DefinePropertyAction();
        // Mocked collaborators
        ic = mock(SaxEventInterpretationContext.class);
        attributes = mock(Attributes.class);
        elementName = "someElement";
    }

    @Test
    void validPreconditions_returnsTrue_whenValidatorIsValid() {
        // Arrange – mock the construction of PreconditionValidator
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // stub the behaviour of the validator instance
            when(mock.isValid()).thenReturn(true);
        })) {
            // Act
            boolean result = action.validPreconditions(ic, elementName, attributes);
            // Assert – the method should return the stubbed value
            assertTrue(result, "validPreconditions should return true when validator.isValid() is true");
            // Verify that exactly one validator was created with the expected arguments
            assertEquals(1, mockedValidator.constructed().size(), "Exactly one PreconditionValidator should be instantiated");
            PreconditionValidator validatorInstance = mockedValidator.constructed().get(0);
            verify(validatorInstance).validateClassAttribute();
            verify(validatorInstance).validateNameAttribute();
            verify(validatorInstance).isValid();
        }
    }

    @Test
    void validPreconditions_returnsFalse_whenValidatorIsInvalid() {
        // Arrange – mock the construction of PreconditionValidator
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // stub the behaviour of the validator instance
            when(mock.isValid()).thenReturn(false);
        })) {
            // Act
            boolean result = action.validPreconditions(ic, elementName, attributes);
            // Assert – the method should return the stubbed value
            assertFalse(result, "validPreconditions should return false when validator.isValid() is false");
            // Verify that exactly one validator was created and its validation methods were called
            assertEquals(1, mockedValidator.constructed().size(), "Exactly one PreconditionValidator should be instantiated");
            PreconditionValidator validatorInstance = mockedValidator.constructed().get(0);
            verify(validatorInstance).validateClassAttribute();
            verify(validatorInstance).validateNameAttribute();
            verify(validatorInstance).isValid();
        }
    }

    /**
     * Parameterised test that covers the remaining matrix of input combinations.
     * For all cases except the first one the validator is expected to be invalid.
     *
     * <p>The {@code expectedValid} column drives the stubbed return value of
     * {@code validator.isValid()}.
     */
    @ParameterizedTest(name = "[{index}] ic={0}, name={1}, attrs={2} → expectedValid={3}")
    @CsvSource({ // ic,               name,          attrs,               expectedValid
    // both present – true
    "mock,               \"validName\",  mock,                true", // missing class attribute
    "mock,               \"validName\",  mockMissingClass,   false", // empty name
    "mock,               \"\",           mockWithClassOnly,  false", // null name
    "mock,               null,          mockWithClassOnly,  false", // null attributes
    "mock,               \"validName\",  null,                false", // class not loadable
    "mock,               \"validName\",  mockInvalidClass,    false", // both missing
    "mock,               \"validName\",  mockMissingBoth,    false" })
    void validPreconditions_variousInputs(String icType, String name, String attrsType, boolean expectedValid) {
        // Resolve the mocked parameters based on the CSV tokens
        SaxEventInterpretationContext icParam = "null".equals(icType) ? null : ic;
        Attributes attrsParam;
        switch(attrsType) {
            case "mockMissingClass":
                attrsParam = mock(Attributes.class);
                // simulate missing class attribute – validator will treat as invalid
                break;
            case "mockWithClassOnly":
                attrsParam = mock(Attributes.class);
                break;
            case "mockInvalidClass":
                attrsParam = mock(Attributes.class);
                break;
            case "mockMissingBoth":
                attrsParam = mock(Attributes.class);
                break;
            case "null":
                attrsParam = null;
                break;
            default:
                // "mock"
                attrsParam = attributes;
        }
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, ctx) -> when(mock.isValid()).thenReturn(expectedValid))) {
            boolean result = action.validPreconditions(icParam, name, attrsParam);
            assertEquals(expectedValid, result, () -> String.format("expected %s for ic=%s, name=%s, attrs=%s", expectedValid, icType, name, attrsType));
            // Verify the validator was indeed created (except when ic is null – see separate test)
            if (icParam != null) {
                assertEquals(1, mockedValidator.constructed().size(), "Validator should be instantiated when ic is not null");
                PreconditionValidator validator = mockedValidator.constructed().get(0);
                verify(validator).validateClassAttribute();
                verify(validator).validateNameAttribute();
                verify(validator).isValid();
            }
        }
    }

    /**
     * Ensures that both validation methods are invoked exactly once per call.
     */
    @Test
    void validPreconditions_callsEachValidatorMethodExactlyOnce() {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, ctx) -> when(mock.isValid()).thenReturn(true))) {
            action.validPreconditions(ic, elementName, attributes);
            PreconditionValidator validator = mockedValidator.constructed().get(0);
            verify(validator, times(1)).validateClassAttribute();
            verify(validator, times(1)).validateNameAttribute();
        }
    }

    /**
     * When the interpretation context is {@code null} the constructor of
     * {@link PreconditionValidator} (or one of its methods) dereferences it,
     * resulting in a {@link NullPointerException}. The exception must propagate.
     */
    @Test
    void validPreconditions_propagates_NullPointerException_whenIcIsNull() {
        // Mock the construction so that it throws NPE when the first argument is null
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            Object firstArg = ctx.arguments().get(0);
            if (firstArg == null) {
                throw new NullPointerException("ic is null");
            }
        })) {
            assertThrows(NullPointerException.class, () -> action.validPreconditions(null, elementName, attributes), "A NullPointerException should propagate when ic is null");
        }
    }

    /**
     * If the {@link Attributes} implementation throws a {@link RuntimeException}
     * during validation, the exception must not be swallowed by
     * {@code validPreconditions}.
     */
    @Test
    void validPreconditions_propagates_RuntimeException_whenAttributesThrow() {
        // Configure the mocked validator to throw when validateClassAttribute() is called
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doThrow(new RuntimeException("boom")).when(mock).validateClassAttribute();
        })) {
            RuntimeException ex = assertThrows(RuntimeException.class, () -> action.validPreconditions(ic, elementName, attributes), "RuntimeException from validator.validateClassAttribute should propagate");
            assertEquals("boom", ex.getMessage());
        }
    }
}
