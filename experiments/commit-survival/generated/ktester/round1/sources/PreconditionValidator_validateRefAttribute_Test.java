package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_validateRefAttribute_Test {

    @Mock
    ContextAware // mock for the ContextAware origin
    origin;

    @Mock
    Context // mock for the Context returned by origin
    context;

    @Mock
    SaxEventInterpretationContext // mock interpretation context
    intercon;

    @Mock
    Attributes // mock XML attributes
    attributes;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure that origin.getContext() returns the mocked Context
        when(origin.getContext()).thenReturn(context);
        // superclass ContextAwareBase.
        when(origin.getContext()).thenReturn(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions after each test to keep them independent
        clearInvocations(origin, context, intercon, attributes);
        // Ensure a clean slate for the next test.
        clearInvocations(origin, context, intercon, attributes);
    }

    /**
     * Helper that creates a real {@link PreconditionValidator} using the mocked
     * collaborators.  The constructor signature is inferred from the original
     * Logback source code (origin, interpretation context, tag, attributes).
     */
    private PreconditionValidator createValidator() {
        return new PreconditionValidator(origin, intercon, "testTag", attributes);
    }

    /**
     * Verifies that {@link PreconditionValidator#validateRefAttribute()} delegates to
     * {@link PreconditionValidator#generic(String)} with the constant
     * {@link JoranConstants#REF_ATTRIBUTE} and returns the same validator instance.
     */
    @Test
    void validateRefAttribute_delegatesToGeneric_andReturnsSelf() {
        // Arrange: create a real validator and then spy on it
        PreconditionValidator realValidator = new PreconditionValidator(origin, intercon, "testTag", attributes);
        PreconditionValidator validatorSpy = spy(realValidator);
        // Stub the generic method to return the spy itself (the real implementation is not needed)
        doReturn(validatorSpy).when(validatorSpy).generic(JoranConstants.REF_ATTRIBUTE);
        // Act
        PreconditionValidator result = validatorSpy.validateRefAttribute();
        // Assert
        // 1. The generic method must have been called exactly once with the correct constant
        verify(validatorSpy, times(1)).generic(JoranConstants.REF_ATTRIBUTE);
        // 2. The method should return the same instance (fluent API style)
        assertSame(validatorSpy, result, "validateRefAttribute should return the same validator instance");
    }

    /* --------------------------------------------------------------------- *
     *  2.  Attribute present and non‑empty (including surrounding whitespace)
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] ref=\"{0}\" → expectedValid={1}")
    @CsvSource({ // plain non‑empty value
    "'myRef', true", // value with surrounding whitespace – should be trimmed
    "'  myRef  ', true" })
    void validateRefAttribute_presentAndNonEmpty(String refValue, boolean expectedValid) {
        // Arrange
        when(attributes.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn(refValue);
        PreconditionValidator validator = createValidator();
        // Act
        PreconditionValidator result = validator.validateRefAttribute();
        // Assert
        assertSame(validator, result, "Method should return the original validator instance");
        assertEquals(expectedValid, validator.isValid(), () -> "Validator should be " + (expectedValid ? "valid" : "invalid") + " when ref attribute is '" + refValue + "'");
    }

    /* --------------------------------------------------------------------- *
     *  3.  Attribute missing (getValue returns null)
     * --------------------------------------------------------------------- */
    @Test
    void validateRefAttribute_attributeMissing() {
        // Arrange
        when(attributes.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn(null);
        PreconditionValidator validator = createValidator();
        // Act
        PreconditionValidator result = validator.validateRefAttribute();
        // Assert
        assertSame(validator, result);
        assertFalse(validator.isValid(), "Validator must be invalid when the \"ref\" attribute is absent");
    }

    /* --------------------------------------------------------------------- *
     *  4.  Attribute present but empty string or whitespace‑only
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] ref=\"{0}\" → expectedValid={1}")
    @CsvSource({ // empty string
    "'', false", // whitespace only
    "'   ', false" })
    void validateRefAttribute_presentButEmptyOrWhitespace(String refValue, boolean expectedValid) {
        // Arrange
        when(attributes.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn(refValue);
        PreconditionValidator validator = createValidator();
        // Act
        PreconditionValidator result = validator.validateRefAttribute();
        // Assert
        assertSame(validator, result);
        assertEquals(expectedValid, validator.isValid(), () -> "Validator should be " + (expectedValid ? "valid" : "invalid") + " for ref value '" + refValue + "'");
    }

    /* --------------------------------------------------------------------- *
     *  5.  Chaining with another validator method (validateNameAttribute)
     * --------------------------------------------------------------------- */
    @Test
    void validateRefAttribute_chainingWithOtherValidatorMethods() {
        // Arrange: a valid "ref" attribute.
        when(attributes.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn("myRef");
        // We do not want to depend on the real implementation of validateNameAttribute,
        // therefore we spy the validator and stub that method to simply return the same
        // instance without changing the validity flag.
        PreconditionValidator real = createValidator();
        PreconditionValidator spy = spy(real);
        doReturn(spy).when(spy).validateNameAttribute();
        // Act: chain the two calls.
        PreconditionValidator chainResult = spy.validateRefAttribute().validateNameAttribute();
        // Assert
        assertSame(spy, chainResult, "Chaining should preserve the original validator instance");
        assertTrue(spy.isValid(), "Validator should remain valid when both ref and name attributes are acceptable");
    }
}