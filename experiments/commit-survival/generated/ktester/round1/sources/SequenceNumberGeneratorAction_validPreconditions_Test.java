package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SequenceNumberGeneratorAction_validPreconditions_Test {

    private SequenceNumberGeneratorAction action;

    private SaxEventInterpretationContext mockContext;

    private Attributes mockAttributes;

    @BeforeEach
    void setupBeforeEach() {
        // Action has a public no‑arg constructor (inherited from BaseModelAction)
        action = new SequenceNumberGeneratorAction();
        // Mock the interpretation context and the SAX attributes that are passed to the method
        mockContext = mock(SaxEventInterpretationContext.class);
        mockAttributes = mock(Attributes.class);
    }

    /**
     * Provides a matrix of (elementName, classAttributeValue, expectedResult) tuples.
     * The {@code classAttributeValue} is only used to make the test data readable;
     * the actual validator behaviour is stubbed via the mock.
     */
    private static Stream<Arguments> classAttributeScenarios() {
        return Stream.of(// Valid class attribute – should yield true
        Arguments.of("sequenceGenerator", "ch.qos.logback.core.util.SequenceNumberGenerator", true), // Missing class attribute – false
        Arguments.of("sequenceGenerator", null, false), // Empty class attribute – false
        Arguments.of("sequenceGenerator", "", false), // Whitespace‑only class attribute – false
        Arguments.of("sequenceGenerator", "   ", false), // Non‑existent class – false
        Arguments.of("sequenceGenerator", "com.example.DoesNotExist", false), // Valid class attribute with a different element name – true
        Arguments.of("someOtherElement", "ch.qos.logback.core.util.SequenceNumberGenerator", true));
    }

    @Test
    void validPreconditions_returnsTrueWhenValidatorIsValid() {
        // GIVEN
        String elementName = "sequenceNumberGenerator";
        // Mock the construction of PreconditionValidator so we can control its behaviour
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            when(mock.isValid()).thenReturn(true);
            doNothing().when(mock).validateClassAttribute();
        })) {
            // WHEN
            boolean result = action.validPreconditions(mockContext, elementName, mockAttributes);
            // THEN
            assertTrue(result, "validPreconditions should return true when the validator reports valid");
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be instantiated");
            PreconditionValidator validator = mocked.constructed().get(0);
            verify(validator, times(1)).validateClassAttribute();
            verify(validator, times(1)).isValid();
        }
    }

    @Test
    void validPreconditions_returnsFalseWhenValidatorIsInvalid() {
        // GIVEN
        String elementName = "sequenceNumberGenerator";
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            when(mock.isValid()).thenReturn(false);
            doNothing().when(mock).validateClassAttribute();
        })) {
            // WHEN
            boolean result = action.validPreconditions(mockContext, elementName, mockAttributes);
            // THEN
            assertFalse(result, "validPreconditions should return false when the validator reports invalid");
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be instantiated");
            PreconditionValidator validator = mocked.constructed().get(0);
            verify(validator, times(1)).validateClassAttribute();
            verify(validator, times(1)).isValid();
        }
    }

    @ParameterizedTest(name = "[{index}] element=''{0}'', classAttr=''{1}'' → expected={2}")
    @MethodSource("classAttributeScenarios")
    void validPreconditions_variousClassAttributes(String elementName, String classAttrValue, boolean expectedResult) {
        // The actual value of the "class" attribute is irrelevant for the test because
        // we mock PreconditionValidator. We just need to make the test data expressive.
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            when(mock.isValid()).thenReturn(expectedResult);
            doNothing().when(mock).validateClassAttribute();
        })) {
            boolean result = action.validPreconditions(mockContext, elementName, mockAttributes);
            assertEquals(expectedResult, result, () -> "validPreconditions should return " + expectedResult + " for element='" + elementName + "' and class attribute='" + classAttrValue + "'");
        }
    }

    @Test
    void validPreconditions_throwsNullPointerExceptionWhenContextIsNull() {
        // GIVEN
        String elementName = "sequenceGenerator";
        // Simulate the constructor of PreconditionValidator throwing NPE because of null context
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // Throw NPE from the initializer to mimic a constructor failure
            throw new NullPointerException("SaxEventInterpretationContext is null");
        })) {
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> action.validPreconditions(null, elementName, mockAttributes), "A NullPointerException should propagate when the context argument is null");
        }
    }

    @Test
    void validPreconditions_throwsNullPointerExceptionWhenElementNameIsNull() {
        // GIVEN
        // Simulate constructor throwing NPE due to null element name
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            throw new NullPointerException("element name is null");
        })) {
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> action.validPreconditions(mockContext, null, mockAttributes), "A NullPointerException should propagate when the element name is null");
        }
    }

    @Test
    void validPreconditions_throwsNullPointerExceptionWhenAttributesIsNull() {
        // GIVEN
        String elementName = "sequenceGenerator";
        // Simulate constructor throwing NPE because attributes argument is null
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            throw new NullPointerException("Attributes is null");
        })) {
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> action.validPreconditions(mockContext, elementName, null), "A NullPointerException should propagate when the Attributes argument is null");
        }
    }

    @Test
    void validPreconditions_propagatesRuntimeExceptionFromValidator() {
        // GIVEN
        String elementName = "sequenceGenerator";
        // Mock validator so that validateClassAttribute throws a RuntimeException
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doThrow(new RuntimeException("boom")).when(mock).validateClassAttribute();
            // isValid will never be called because exception occurs first
        })) {
            // WHEN / THEN
            RuntimeException ex = assertThrows(RuntimeException.class, () -> action.validPreconditions(mockContext, elementName, mockAttributes), "RuntimeException from validator.validateClassAttribute should propagate");
            assertEquals("boom", ex.getMessage());
        }
    }

    @Test
    void validPreconditions_propagatesIllegalArgumentExceptionFromValidatorConstructor() {
        // GIVEN
        String elementName = "sequenceGenerator";
        // Force the constructor of PreconditionValidator to throw IllegalArgumentException
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            throw new IllegalArgumentException("invalid arguments");
        })) {
            // WHEN / THEN
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> action.validPreconditions(mockContext, elementName, mockAttributes), "IllegalArgumentException from validator constructor should propagate");
            assertEquals("invalid arguments", ex.getMessage());
        }
    }
}
