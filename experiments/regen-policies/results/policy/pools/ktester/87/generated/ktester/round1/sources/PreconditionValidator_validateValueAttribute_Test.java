package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_validateValueAttribute_Test {

    @Mock
    ContextAware mockOrigin;

    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpretationContext mockSeic;

    @Mock
    Attributes mockAttributes;

    PreconditionValidator realValidator;
    PreconditionValidator validatorSpy;

    @BeforeEach
    void setupBeforeEach() {
        // ContextAware provides a Context; we need to stub that call
        when(mockOrigin.getContext()).thenReturn(mockContext);

        // Build a real instance with the mocked collaborators
        realValidator = new PreconditionValidator(mockOrigin, mockSeic, "testTag", mockAttributes);
        // Spy on the real instance so we can verify the delegation to validateGivenAttribute
        validatorSpy = spy(realValidator);

        // Stub the delegated method to return the spy itself (fluent API style)
        when(validatorSpy.validateGivenAttribute(anyString())).thenReturn(validatorSpy);

        // Stub methods that would otherwise need a full Logback environment
        doNothing().when(validatorSpy).addError(anyString());
        doReturn("").when(validatorSpy).getLocationSuffix();
        // By default, no attribute is considered invalid
        doReturn(false).when(validatorSpy).isInvalidAttribute(anyString());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions after each test
        reset(mockOrigin, mockContext, mockSeic, mockAttributes, validatorSpy);
        // Reset static field modifications (for the illegal‑argument test)
        try {
            Field valueAttr = JoranConstants.class.getDeclaredField("VALUE_ATTR");
            valueAttr.setAccessible(true);
            valueAttr.set(null, "value");
        } catch (Exception ignored) {
        }
    }

    /**
     * Sets the internal {@code valid} flag via reflection.
     */
    private void setValidFlag(PreconditionValidator v, boolean flag) throws Exception {
        Field f = PreconditionValidator.class.getDeclaredField("valid");
        f.setAccessible(true);
        f.setBoolean(v, flag);
    }

    /**
     * Retrieves the internal {@code valid} flag via reflection.
     */
    private boolean getValidFlag(PreconditionValidator v) throws Exception {
        Field f = PreconditionValidator.class.getDeclaredField("valid");
        f.setAccessible(true);
        return f.getBoolean(v);
    }

    /**
     * Helper class to drive the parameterized test.
     */
    private static class AttributeScenario {

        final String name;
        final String attributeValue;
        final boolean forceInvalid;
        final boolean expectedValid;
        final boolean expectError;
        final String expectedErrorFragment;

        AttributeScenario(String name,
                          String attributeValue,
                          boolean forceInvalid,
                          boolean expectedValid,
                          boolean expectError,
                          String expectedErrorFragment) {
            this.name = name;
            this.attributeValue = attributeValue;
            this.forceInvalid = forceInvalid;
            this.expectedValid = expectedValid;
            this.expectError = expectError;
            this.expectedErrorFragment = expectedErrorFragment;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    static Stream<AttributeScenario> attributeScenarios() {
        return Stream.of(
                new AttributeScenario("nonEmpty", "myValue", false, true, false, null),
                new AttributeScenario("trimmedNonEmpty", "  validValue  ", false, true, false, null),
                new AttributeScenario("internalSpaces", "foo bar baz", false, true, false, null),
                new AttributeScenario("placeholder", "${HOME}/config", false, true, false, null),
                new AttributeScenario("missing", null, false, false, true, "Missing required attribute [value]"),
                new AttributeScenario("empty", "", false, false, true, "Attribute [value] cannot be empty"),
                new AttributeScenario("whitespace", "   ", false, false, true, "Attribute [value] cannot be empty"),
                new AttributeScenario("invalidByRule", "bad!value", true, false, true, "Invalid attribute [value]")
        );
    }

    @Test
    void validateValueAttribute_delegatesToValidateGivenAttribute_andReturnsSelf() {
        // When
        PreconditionValidator result = validatorSpy.validateValueAttribute();
        // Then
        assertSame(validatorSpy, result, "validateValueAttribute should return the same instance");
        verify(validatorSpy, times(1)).validateGivenAttribute(JoranConstants.VALUE_ATTR);
    }

    @Test
    void validateValueAttribute_propagatesResultFromValidateGivenAttribute() {
        // Arrange: make validateGivenAttribute return a different mock instance
        PreconditionValidator differentInstance = mock(PreconditionValidator.class);
        when(validatorSpy.validateGivenAttribute(JoranConstants.VALUE_ATTR)).thenReturn(differentInstance);
        // Act
        PreconditionValidator result = validatorSpy.validateValueAttribute();
        // Assert
        assertSame(differentInstance, result,
                "validateValueAttribute should return whatever validateGivenAttribute returns");
        verify(validatorSpy, times(1)).validateGivenAttribute(JoranConstants.VALUE_ATTR);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("attributeScenarios")
    void validateValueAttribute_variousScenarios(AttributeScenario scenario) throws Exception {
        // Arrange
        when(mockAttributes.getValue(JoranConstants.VALUE_ATTR)).thenReturn(scenario.attributeValue);
        if (scenario.forceInvalid) {
            doReturn(true).when(validatorSpy).isInvalidAttribute(JoranConstants.VALUE_ATTR);
        } else {
            doReturn(false).when(validatorSpy).isInvalidAttribute(JoranConstants.VALUE_ATTR);
        }

        // Act
        PreconditionValidator result = validatorSpy.validateValueAttribute();

        // Assert – fluent API returns the same instance
        assertSame(validatorSpy, result, "validateValueAttribute must return the same validator instance");

        // Assert – internal valid flag matches expectation
        assertEquals(scenario.expectedValid, getValidFlag(validatorSpy),
                "Validator's internal valid flag should be " + scenario.expectedValid);

        // Assert – error logging behaviour
        if (scenario.expectError) {
            verify(validatorSpy, times(1)).addError(argThat(msg -> msg.contains(scenario.expectedErrorFragment)));
        } else {
            verify(validatorSpy, never()).addError(anyString());
        }
    }

    @Test
    void validateValueAttribute_preservesPreviousInvalidState() throws Exception {
        // make validator already invalid
        setValidFlag(validatorSpy, false);
        when(mockAttributes.getValue(JoranConstants.VALUE_ATTR)).thenReturn("validNow");
        // Act
        validatorSpy.validateValueAttribute();
        // The validator must stay invalid and must not log a new error
        assertFalse(getValidFlag(validatorSpy), "Validator should remain invalid");
        verify(validatorSpy, never()).addError(anyString());
    }

    @Test
    void validateValueAttribute_throwsNPE_whenAttributesIsNull() {
        PreconditionValidator v = new PreconditionValidator(mockOrigin, mockSeic, "testTag", null);
        assertThrows(NullPointerException.class, v::validateValueAttribute,
                "Calling validateValueAttribute with a null Attributes should throw NPE");
    }

    @Test
    void validateValueAttribute_throwsNPE_whenTagIsNull() {
        PreconditionValidator v = new PreconditionValidator(mockOrigin, mockSeic, null, mockAttributes);
        when(mockAttributes.getValue(JoranConstants.VALUE_ATTR)).thenReturn("some");
        assertThrows(NullPointerException.class, v::validateValueAttribute,
                "Calling validateValueAttribute with a null tag should throw NPE");
    }

    @Test
    void validateValueAttribute_throwsNPE_whenSeicIsNull_andAttributeMissing() {
        // attribute missing triggers addMissingAttributeError which uses seic
        PreconditionValidator v = new PreconditionValidator(mockOrigin, null, "testTag", mockAttributes);
        when(mockAttributes.getValue(JoranConstants.VALUE_ATTR)).thenReturn(null);
        assertThrows(NullPointerException.class, v::validateValueAttribute,
                "Missing attribute with null SaxEventInterpretationContext should throw NPE");
    }

    @Test
    void validateValueAttribute_throwsIAE_whenConstantIsNull() throws Exception {
        // corrupt the static constant
        Field field = JoranConstants.class.getDeclaredField("VALUE_ATTR");
        field.setAccessible(true);
        field.set(null, null);
        // The validator will forward the null to validateGivenAttribute which should
        // validate the argument and throw IllegalArgumentException.
        assertThrows(IllegalArgumentException.class, validatorSpy::validateValueAttribute,
                "validateValueAttribute should throw IllegalArgumentException when the constant is null");
    }
}