package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_generic_Test {

    @Mock
    ContextAware origin; // mock for the ContextAware origin

    @Mock
    SaxEventInterpretationContext intercon; // mock for the interpretation context

    @Mock
    Attributes attributes; // mock for the XML attributes

    // instance under test
    PreconditionValidator validator;

    /**
     * Common test data
     */
    private static final String TAG_NAME = "testTag";

    private static final String MISSING_ATTR = "missingAttr";

    private static final String PRESENT_ATTR = "presentAttr";

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh validator for each test.
        validator = new PreconditionValidator(origin, intercon, TAG_NAME, attributes);
    }

    /**
     * Group: attribute presence validation **
     */
    private static Stream<Arguments> presenceValidationProvider() {
        return Stream.of(
                Arguments.of("username", "johnDoe", true, false, "login", 42, null),
                Arguments.of("password", null, false, true, "login", 7,
                        "Missing attribute [password] in element [login] near line 7"),
                Arguments.of("token", "", false, true, "auth", 13,
                        "Missing attribute [token] in element [auth] near line 13")
        );
    }

    /**
     * Returns {@code true} if no validation error has been recorded yet.
     */
    public boolean isValid() {
        // This method is not used by the tests (they call validator.isValid()),
        // but it is kept to reflect the original structure.
        return true;
    }

    /**
     * When the requested attribute is missing (null) the validator must
     *   – call {@code addError} on the origin,
     *   – set its internal {@code valid} flag to {@code false},
     *   – and return itself.
     */
//     @Test
//     void generic_whenAttributeIsMissing_addsErrorAndInvalidates() {
//         // Arrange
//         when(attributes.getValue(MISSING_ATTR)).thenReturn(null);
//         // Action#getLineNumber is a static helper; we stub it to avoid NPE and make the message deterministic.
//         try (MockedStatic<Action> mockedAction = mockStatic(Action.class)) {
//             mockedAction.when(() -> Action.getLineNumber(intercon)).thenReturn(99);
//             // Act
//             PreconditionValidator returned = validator.generic(MISSING_ATTR);
//             // Assert
//             assertSame(validator, returned, "generic() should return the same validator instance");
//             assertFalse(validator.isValid(), "Validator should be marked as invalid when attribute is missing");
//             // Verify that an error message containing the attribute name, tag and line number was sent.
//             ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
//             verify(origin, times(1)).addError(captor.capture());
//             String loggedMessage = captor.getValue();
//             assertTrue(loggedMessage.contains("Missing attribute [" + MISSING_ATTR + "]"),
//                     "Error message should mention the missing attribute");
//             assertTrue(loggedMessage.contains("element [" + TAG_NAME + "]"),
//                     "Error message should mention the element name");
//             assertTrue(loggedMessage.contains("near line 99"),
//                     "Error message should contain the line number supplied by Action.getLineNumber");
//         }
//     }

    /**
     * When the attribute is present and non‑empty the validator must keep the
     * {@code valid} flag true and must not log any error.
     */
    @Test
    void generic_whenAttributeIsPresent_keepsValidAndDoesNotLogError() {
        // Arrange
        when(attributes.getValue(PRESENT_ATTR)).thenReturn("someValue");
        // Act
        PreconditionValidator returned = validator.generic(PRESENT_ATTR);
        // Assert
        assertSame(validator, returned, "generic() should return the same validator instance");
        assertTrue(validator.isValid(), "Validator should remain valid when attribute is present");
        verify(origin, never()).addError(anyString());
    }

    /**
     * The helper {@code OptionHelper.isNullOrEmpty} treats an empty string as missing.
     * This test ensures that an empty value triggers the same error handling as a null value.
     */
    @Test
    void generic_whenAttributeIsEmptyString_isTreatedAsMissing() {
        // Arrange
        when(attributes.getValue(MISSING_ATTR)).thenReturn("");
        try (MockedStatic<Action> mockedAction = mockStatic(Action.class)) {
            mockedAction.when(() -> Action.getLineNumber(intercon)).thenReturn(1);
            // Act
            validator.generic(MISSING_ATTR);
            // Assert
            assertFalse(validator.isValid(), "Validator should be invalid when attribute value is empty");
            verify(origin, times(1)).addError(anyString());
        }
    }

    /**
     * Verify that the method can be chained – calling {@code generic} repeatedly
     * does not break the internal state.
     */
    @Test
    void generic_canBeChainedMultipleTimes() {
        // Arrange
        when(attributes.getValue("attr1")).thenReturn("v1");
        when(attributes.getValue("attr2")).thenReturn(null);
        try (MockedStatic<Action> mockedAction = mockStatic(Action.class)) {
            mockedAction.when(() -> Action.getLineNumber(intercon)).thenReturn(10);
            // Act
            validator.generic("attr1")
                    .generic("attr2");
            // Assert
            assertFalse(validator.isValid(), "Validator should be invalid after a missing attribute in the chain");
            verify(origin, times(1)).addError(anyString());
        }
    }

//     @ParameterizedTest(name = "[{index}] generic(''{0}'') on tag ''{5}''")
//     @MethodSource("presenceValidationProvider")
//     void generic_attributePresenceValidation(String attributeName,
//                                              String attributeValue,
//                                              boolean expectedValid,
//                                              boolean expectError,
//                                              String tag,
//                                              int lineNumber,
//                                              String expectedMessageFragment) {
//         // Arrange
//         validator.tag = tag;
//         when(attributes.getValue(attributeName)).thenReturn(attributeValue);
//         try (MockedStatic<Action> mockedAction = mockStatic(Action.class)) {
//             mockedAction.when(() -> Action.getLineNumber(intercon)).thenReturn(lineNumber);
//             // Act
//             PreconditionValidator returned = validator.generic(attributeName);
//             // Assert common expectations
//             assertSame(validator, returned, "generic() must return the same instance");
//             assertEquals(expectedValid, validator.isValid(),
//                     "Validator valid flag does not match expectation for attribute '" + attributeName + "'");
//             // Verify error handling
//             if (expectError) {
//                 ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
//                 verify(origin, times(1)).addError(captor.capture());
//                 String logged = captor.getValue();
//                 assertNotNull(logged);
//                 assertTrue(logged.contains(expectedMessageFragment),
//                         "Error message should contain expected fragment: " + expectedMessageFragment);
//             } else {
//                 verify(origin, never()).addError(anyString());
//             }
//         }
//     }

    @Test
    void generic_nullAttributeName_throwsNullPointerException() {
        // Arrange
        when(attributes.getValue(null)).thenThrow(NullPointerException.class);
        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> validator.generic(null),
                "Passing null as attributeName should propagate NullPointerException");
    }

//     @Test
//     void generic_emptyAttributeName_isTreatedAsMissing() {
//         // Arrange
//         validator.tag = "someTag";
//         when(attributes.getValue("")).thenReturn(null);
//         try (MockedStatic<Action> mockedAction = mockStatic(Action.class)) {
//             mockedAction.when(() -> Action.getLineNumber(intercon)).thenReturn(55);
//             // Act
//             validator.generic("");
//             // Assert
//             assertFalse(validator.isValid(), "Empty attribute name should be treated as missing");
//             ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
//             verify(origin, times(1)).addError(captor.capture());
//             String msg = captor.getValue();
//             assertTrue(msg.contains("Missing attribute [] in element [someTag]"),
//                     "Error message should reference the empty attribute name");
//             assertTrue(msg.contains("near line 55"));
//         }
//     }

    @Test
    void generic_attributeValueIsWhitespace_isNotConsideredMissing() {
        // Arrange
        validator.tag = "whitespaceTag";
        // three spaces
        when(attributes.getValue("description")).thenReturn("   ");
        // Act
        validator.generic("description");
        // Assert
        assertTrue(validator.isValid(), "Whitespace‑only value should not be considered missing");
        verify(origin, never()).addError(anyString());
    }

    @Test
    void generic_nullAttributesField_throwsNullPointerException() {
        // Construct a validator with a null Attributes reference
        PreconditionValidator validatorWithNullAttrs = new PreconditionValidator(origin, intercon, "anyTag", null);
        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> validatorWithNullAttrs.generic("id"),
                "Calling generic when 'attributes' is null must throw NPE");
    }

    @Test
    void generic_alreadyInvalidState_doesNotResetValidityOrLogError() {
        // Arrange: first call makes validator invalid
        when(attributes.getValue("first")).thenReturn(null);
        try (MockedStatic<Action> mockedAction = mockStatic(Action.class)) {
            mockedAction.when(() -> Action.getLineNumber(intercon)).thenReturn(1);
            validator.generic("first");
        }
        assertFalse(validator.isValid(), "Pre‑condition: validator must be invalid after first call");
        // Reset interactions for clearer verification of the second call
        clearInvocations(origin);
        // Second call with a present, non‑empty attribute
        when(attributes.getValue("username")).thenReturn("john");
        // Act
        validator.generic("username");
        // Assert: validity stays false, no new error logged
        assertFalse(validator.isValid(), "Validator must remain invalid after subsequent successful checks");
        verify(origin, never()).addError(anyString());
    }

    @Test
    void generic_attributeWithLeadingTrailingSpaces_isValid() {
        // Arrange
        validator.tag = "pathTag";
        when(attributes.getValue("path")).thenReturn(" /home/user ");
        // No need to mock Action.getLineNumber because no error will be logged
        // Act
        validator.generic("path");
        // Assert
        assertTrue(validator.isValid(), "Value with surrounding spaces should be considered non‑empty");
        verify(origin, never()).addError(anyString());
    }

    /**
     * Group: intercon null handling **
     */
    @Test
    void generic_interconIsNull_throwsNullPointerExceptionWhenBuildingMessage() {
        // Construct validator with null intercon
        PreconditionValidator validatorWithNullIntercon = new PreconditionValidator(origin, null, "someTag", attributes);
        when(attributes.getValue("missingAttr")).thenReturn(null);
        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> validatorWithNullIntercon.generic("missingAttr"),
                "When intercon is null, building the error message should throw NPE");
    }
}