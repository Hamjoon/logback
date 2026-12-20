package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_isInvalidAttribute_Test {

    @Mock
    ContextAware // required by the constructor
    mockContextAware;

    @Mock
    SaxEventInterpretationContext // required by the constructor
    mockSeic;

    @Mock
    Attributes // the Attributes instance used by the validator
    mockAttributes;

    // instance under test
    PreconditionValidator validator;

    private static class ArgumentsHolder {

        final String attributeName;

        final String stubbedValue;

        final boolean expected;

        final String description;

        ArgumentsHolder(String attributeName, String stubbedValue, boolean expected, String description) {
            this.attributeName = attributeName;
            this.stubbedValue = stubbedValue;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The ContextAware mock must return a non‑null Context for the base class.
        // In real Logback code the ContextAwareBase calls origin.getContext(),
        // but the method under test does not touch the context, so a simple stub is enough.
        when(mockContextAware.getContext()).thenReturn(null);
        // Create a fresh validator before each test.
        // The tag name is irrelevant for isInvalidAttribute, we can use any string.
        validator = new PreconditionValidator(mockContextAware, mockSeic, "testTag", mockAttributes);
    }

    private static Stream<ArgumentsHolder> additionalValidationProvider() {
        return Stream.of(// attributeName, stubbed return value, expected result, description
        new ArgumentsHolder("description", "  detailed  ", false, "Value contains non‑space characters surrounded by spaces – should be valid."), new ArgumentsHolder("emptySpace", "\t\n", true, "Value consists only of tab and newline – should be invalid."), new ArgumentsHolder("", "value", false, "Empty attribute name but stub supplies a non‑empty value – should be valid."), new ArgumentsHolder("numeric", "0", false, "Numeric string \"0\" is non‑empty – should be valid."), new ArgumentsHolder("mixedSpaces", " \t ", true, "Value contains only space and tab – should be invalid."));
    }

    @Test
    void returnsTrueWhenAttributeIsNull() {
        // Arrange
        when(mockAttributes.getValue("missing")).thenReturn(null);
        // Act
        boolean result = validator.isInvalidAttribute("missing");
        // Assert
        assertTrue(result, "Attribute with null value should be considered invalid");
    }

    @Test
    void returnsTrueWhenAttributeIsEmptyString() {
        // Arrange
        when(mockAttributes.getValue("empty")).thenReturn("");
        // Act
        boolean result = validator.isInvalidAttribute("empty");
        // Assert
        assertTrue(result, "Attribute with empty string should be considered invalid");
    }

    @Test
    void returnsTrueWhenAttributeIsAllSpaces() {
        // Arrange
        when(mockAttributes.getValue("spaces")).thenReturn("   \t  ");
        // Act
        boolean result = validator.isInvalidAttribute("spaces");
        // Assert
        assertTrue(result, "Attribute consisting only of whitespace should be considered invalid");
    }

    @Test
    void returnsFalseWhenAttributeHasNonWhitespaceContent() {
        // Arrange
        when(mockAttributes.getValue("valid")).thenReturn("someValue");
        // Act
        boolean result = validator.isInvalidAttribute("valid");
        // Assert
        assertFalse(result, "Attribute with non‑empty, non‑whitespace value should be considered valid");
    }

    @Test
    void returnsFalseWhenAttributeHasMixedWhitespaceAndContent() {
        // Arrange
        when(mockAttributes.getValue("mixed")).thenReturn("  value  ");
        // Act
        boolean result = validator.isInvalidAttribute("mixed");
        // Assert
        assertFalse(result, "Attribute containing non‑whitespace characters should be considered valid");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("additionalValidationProvider")
    void additionalAttributeValueValidation(ArgumentsHolder args) {
        // Arrange
        when(mockAttributes.getValue(args.attributeName)).thenReturn(args.stubbedValue);
        // Act
        boolean result = validator.isInvalidAttribute(args.attributeName);
        // Assert
        assertEquals(args.expected, result, () -> "Unexpected validation result for attribute '" + args.attributeName + "': " + args.description);
    }

    @Test
    void throwsNpeWhenAttributesFieldIsNull() {
        // Create a validator with a null Attributes reference.
        PreconditionValidator validatorWithNullAttrs = new PreconditionValidator(mockContextAware, mockSeic, "testTag", null);
        // Act & Assert – the NPE should propagate from attributes.getValue(...)
        assertThrows(NullPointerException.class, () -> validatorWithNullAttrs.isInvalidAttribute("id"), "Calling isInvalidAttribute when the internal Attributes field is null should throw NPE");
    }

    @Test
    void propagatesIllegalArgumentExceptionFromAttributes() {
        // Arrange – stub throws when the specific attribute name is requested.
        when(mockAttributes.getValue("bad")).thenThrow(new IllegalArgumentException("bad attribute"));
        // Act & Assert
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> validator.isInvalidAttribute("bad"), "Exception from Attributes#getValue should propagate unchanged");
        assertEquals("bad attribute", thrown.getMessage());
    }

    @Test
    void propagatesNullPointerExceptionWhenAttributeNameIsNullAndStubThrows() {
        // Arrange – configure the mock to throw NPE when called with null.
        when(mockAttributes.getValue(null)).thenThrow(new NullPointerException("null name"));
        // Act & Assert
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> validator.isInvalidAttribute(null), "Null attribute name causing Attributes#getValue to throw should propagate");
        assertEquals("null name", thrown.getMessage());
    }
}
