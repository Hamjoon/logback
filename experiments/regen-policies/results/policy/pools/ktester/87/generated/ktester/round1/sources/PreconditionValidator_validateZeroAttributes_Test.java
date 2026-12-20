package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_validateZeroAttributes_Test {

    @Mock
    ContextAware // the object that created the validator
    origin;

    @Mock
    Context // context returned by the origin
    context;

    @Mock
    SaxEventInterpretationContext // interpretation context used by the validator
    seic;

    @Mock
    Attributes // attributes supplied to the validator
    attributes;

    @BeforeEach
    void setupBeforeEach() {
        // The validator expects the origin to provide a non‑null Context.
        when(origin.getContext()).thenReturn(context);
    }

    /**
     * Provides a combination of {@code tag}, line number and the exact expected
     * error message for the three edge cases described in the JSON test data.
     */
    private static Stream<Arguments> zeroAttributesAdditionalProvider() {
        return Stream.of(// tag = null, line = 7
        Arguments.of(null, 7, "Element [null] should have no attributes, near line 7"), // tag = empty string, line = 0
        Arguments.of("", 0, "Element [] should have no attributes, near line 0"), // tag = "complexTag", line = 9999
        Arguments.of("complexTag", 9999, "Element [complexTag] should have no attributes, near line 9999"));
    }

    @Test
    void validateZeroAttributes_whenAttributesIsNull_returnsSelfAndRemainsValid() {
        // Arrange – attributes are null, so we pass null to the constructor.
        PreconditionValidator validator = spy(new PreconditionValidator(origin, seic, "testTag", null));
        // Act
        PreconditionValidator result = validator.validateZeroAttributes();
        // Assert
        assertSame(validator, result, "Method should return the same validator instance");
        assertTrue(validator.isValid(), "Validator should stay valid when attributes are null");
        verify(validator, never()).addError(anyString());
    }

    @Test
    void validateZeroAttributes_whenNoAttributes_present_staysValid() {
        // Arrange – attributes length is 0.
        when(attributes.getLength()).thenReturn(0);
        PreconditionValidator validator = spy(new PreconditionValidator(origin, seic, "testTag", attributes));
        // Act
        PreconditionValidator result = validator.validateZeroAttributes();
        // Assert
        assertSame(validator, result);
        assertTrue(validator.isValid(), "Validator should stay valid when there are no attributes");
        verify(validator, never()).addError(anyString());
    }

    @Test
    void validateZeroAttributes_whenAttributesPresent_marksInvalidAndAddsError() {
        // Arrange – attributes length is non‑zero.
        when(attributes.getLength()).thenReturn(3);
        PreconditionValidator validator = spy(new PreconditionValidator(origin, seic, "testTag", attributes));
        // Mock the static call Action.getLineNumber(seic) to return a deterministic line number.
        try (MockedStatic<Action> mockedAction = mockStatic(Action.class)) {
            mockedAction.when(() -> Action.getLineNumber(seic)).thenReturn(42);
            // Act
            PreconditionValidator result = validator.validateZeroAttributes();
            // Assert
            assertSame(validator, result);
            assertFalse(validator.isValid(), "Validator must be marked invalid when attributes are present");
            // Verify that an appropriate error message was added.
            ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
            verify(validator, times(1)).addError(captor.capture());
            String errorMessage = captor.getValue();
            assertAll(() -> assertTrue(errorMessage.contains("Element [testTag] should have no attributes"), "Error message should mention the element name and the problem"), () -> assertTrue(errorMessage.contains("near line 42"), "Error message should contain the line number supplied by Action.getLineNumber"));
        }
    }

    @ParameterizedTest(name = "tag=''{0}'', line={1}")
    @MethodSource("zeroAttributesAdditionalProvider")
    void validateZeroAttributes_additionalCases(String tag, int lineNumber, String expectedMessage) {
        // Arrange – any positive length forces the validator to treat the element as invalid.
        when(attributes.getLength()).thenReturn(1);
        PreconditionValidator validator = spy(new PreconditionValidator(origin, seic, tag, attributes));
        try (MockedStatic<Action> mockedAction = mockStatic(Action.class)) {
            mockedAction.when(() -> Action.getLineNumber(seic)).thenReturn(lineNumber);
            // Act
            PreconditionValidator result = validator.validateZeroAttributes();
            // Assert
            assertSame(validator, result, "Validator should return itself");
            assertFalse(validator.isValid(), "Validator must be marked invalid when attributes are present");
            // Verify the exact error message.
            ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
            verify(validator, times(1)).addError(captor.capture());
            assertEquals(expectedMessage, captor.getValue(), "Error message must match the expected format for tag='" + tag + "' and line=" + lineNumber);
        }
    }
}
