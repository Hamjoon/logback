package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.anyString;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.*;

@ExtendWith(MockitoExtension.class)
class AppenderAction_validPreconditions_Test {

    private Context mockContext;

    private SaxEventInterpreter mockInterpreter;

    private SaxEventInterpretationContext ic;

    private Attributes mockAttributes;

    private MockedConstruction<PreconditionValidator> validatorConstruction;

    private static class TestCase {

        final String description;

        final SaxEventInterpretationContext ic;

        final String elementName;

        final Attributes attributes;

        final Boolean expectedResult;

        final Class<? extends Throwable> expectedException;

        TestCase(String description, SaxEventInterpretationContext ic, String elementName, Attributes attributes, Boolean expectedResult, Class<? extends Throwable> expectedException) {
            this.description = description;
            this.ic = ic;
            this.elementName = elementName;
            this.attributes = attributes;
            this.expectedResult = expectedResult;
            this.expectedException = expectedException;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        mockContext = mock(Context.class);
        mockInterpreter = mock(SaxEventInterpreter.class);
        ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        mockAttributes = mock(Attributes.class);
    }

    @AfterEach
    void teardownAfterEach() {
        if (validatorConstruction != null) {
            validatorConstruction.close();
            validatorConstruction = null;
        }
    }

    static Stream<TestCase> testCases() {
        // Attributes mock that throws on any getValue call
        Attributes throwingAttrs = mock(Attributes.class);
        when(throwingAttrs.getValue(anyString())).thenThrow(new RuntimeException("boom"));
        return Stream.of(new TestCase("Both 'class' and 'name' attributes are present and valid", mock(SaxEventInterpretationContext.class), "FILE", attrs("ch.qos.logback.core.FileAppender", "FILE"), true, null), new TestCase("'class' attribute refers to a non‑loadable class", mock(SaxEventInterpretationContext.class), "FILE", attrs("non.existing.Appender", "FILE"), false, null), new TestCase("'class' attribute is missing (null)", mock(SaxEventInterpretationContext.class), "FILE", attrs(null, "FILE"), false, null), new TestCase("'name' attribute is empty", mock(SaxEventInterpretationContext.class), "FILE", attrs("ch.qos.logback.core.FileAppender", ""), false, null), new TestCase("'name' attribute is missing (null)", mock(SaxEventInterpretationContext.class), "FILE", attrs("ch.qos.logback.core.FileAppender", null), false, null), new TestCase("Both 'class' and 'name' attributes are invalid", mock(SaxEventInterpretationContext.class), "FILE", attrs("invalid.Class", ""), false, null), new TestCase("Attributes argument itself is null", mock(SaxEventInterpretationContext.class), "FILE", null, false, null), new TestCase("SaxEventInterpretationContext is null", null, "FILE", attrs("ch.qos.logback.core.FileAppender", "FILE"), false, null), new TestCase("'class' attribute is empty string", mock(SaxEventInterpretationContext.class), "FILE", attrs("", "FILE"), false, null), new TestCase("'class' attribute contains only whitespace", mock(SaxEventInterpretationContext.class), "FILE", attrs("   ", "FILE"), false, null), new TestCase("'name' attribute contains only whitespace", mock(SaxEventInterpretationContext.class), "FILE", attrs("ch.qos.logback.core.FileAppender", "   "), false, null), new TestCase("Element name parameter is null", mock(SaxEventInterpretationContext.class), null, attrs("ch.qos.logback.core.FileAppender", "FILE"), false, null), new TestCase("Element name parameter is empty string", mock(SaxEventInterpretationContext.class), "", attrs("ch.qos.logback.core.FileAppender", "FILE"), false, null), new TestCase("Attributes implementation throws RuntimeException on getValue", mock(SaxEventInterpretationContext.class), "FILE", throwingAttrs, false, null), new TestCase("All three arguments are null – expect NullPointerException", null, null, null, null, NullPointerException.class));
    }

    private static Object getField(Object target, String fieldName) {
        try {
            var field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(target);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access field '" + fieldName + "' on PreconditionValidator mock: " + e);
            return null;
        }
    }

    /**
     * Helper that creates a mock {@link Attributes} returning the supplied values.
     */
    private static Attributes attrs(String classValue, String nameValue) {
        Attributes a = mock(Attributes.class);
        when(a.getValue("class")).thenReturn(classValue);
        when(a.getValue("name")).thenReturn(nameValue);
        return a;
    }

    @Test
    void validPreconditions_returnsTrue_whenValidatorIsValid() {
        // Arrange – mock the construction of PreconditionValidator
        validatorConstruction = Mockito.mockConstruction(PreconditionValidator.class, (mock, context) -> {
            // The validator should report a successful validation
            when(mock.isValid()).thenReturn(true);
        });
        AppenderAction action = new AppenderAction();
        // Act
        boolean result = action.validPreconditions(ic, "someName", mockAttributes);
        // Assert
        assertTrue(result, "validPreconditions should return true when validator.isValid() is true");
        // Verify that the validator was created with the expected arguments
        assertEquals(1, validatorConstruction.constructed().size(), "Exactly one PreconditionValidator instance should be created");
        PreconditionValidator createdValidator = validatorConstruction.constructed().get(0);
        // Use reflection to inspect fields (PreconditionValidator does not expose getters)
        assertSame(action, getField(createdValidator, "action"), "Validator should receive the current Action instance");
        assertSame(ic, getField(createdValidator, "interpretationContext"), "Validator should receive the same SaxEventInterpretationContext");
        assertEquals("someName", getField(createdValidator, "elementName"), "Validator should receive the element name passed to validPreconditions");
        assertSame(mockAttributes, getField(createdValidator, "attributes"), "Validator should receive the same Attributes instance");
        // Verify that the validator's validation methods were invoked
        verify(createdValidator).validateClassAttribute();
        verify(createdValidator).validateNameAttribute();
        verify(createdValidator).isValid();
    }

    @Test
    void validPreconditions_returnsFalse_whenValidatorIsInvalid() {
        // Arrange – mock the construction of PreconditionValidator to return false
        validatorConstruction = Mockito.mockConstruction(PreconditionValidator.class, (mock, context) -> {
            when(mock.isValid()).thenReturn(false);
        });
        AppenderAction action = new AppenderAction();
        // Act
        boolean result = action.validPreconditions(ic, "anotherName", mockAttributes);
        // Assert
        assertFalse(result, "validPreconditions should return false when validator.isValid() is false");
        // Verify interactions similar to the true case
        assertEquals(1, validatorConstruction.constructed().size(), "Exactly one PreconditionValidator instance should be created");
        PreconditionValidator createdValidator = validatorConstruction.constructed().get(0);
        verify(createdValidator).validateClassAttribute();
        verify(createdValidator).validateNameAttribute();
        verify(createdValidator).isValid();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("testCases")
    void validPreconditions_behaviour(TestCase tc) {
        if (tc.expectedException != null) {
            AppenderAction action = new AppenderAction();
            assertThrows(tc.expectedException, () -> action.validPreconditions(tc.ic, tc.elementName, tc.attributes), "Expected exception for case: " + tc.description);
            return;
        }
        validatorConstruction = Mockito.mockConstruction(PreconditionValidator.class, (mock, context) -> {
            when(mock.isValid()).thenReturn(tc.expectedResult);
        });
        AppenderAction action = new AppenderAction();
        boolean result = action.validPreconditions(tc.ic, tc.elementName, tc.attributes);
        assertEquals(tc.expectedResult, result, "validPreconditions returned unexpected value for case: " + tc.description);
        assertEquals(1, validatorConstruction.constructed().size(), "Exactly one PreconditionValidator should be created");
        PreconditionValidator validator = validatorConstruction.constructed().get(0);
        assertSame(action, getField(validator, "action"), "Validator should receive the current AppenderAction instance");
        assertSame(tc.ic, getField(validator, "interpretationContext"), "Validator should receive the provided SaxEventInterpretationContext");
        assertEquals(tc.elementName, getField(validator, "elementName"), "Validator should receive the element name argument");
        assertSame(tc.attributes, getField(validator, "attributes"), "Validator should receive the Attributes instance passed to validPreconditions");
        verify(validator).validateClassAttribute();
        verify(validator).validateNameAttribute();
        verify(validator).isValid();
    }
}
