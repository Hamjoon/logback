package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SequenceNumberGeneratorAction_validPreconditions_Test {

    // -----------------------------------------------------------------------
    @Mock
    SaxEventInterpretationContext mockContext;

    @Mock
    Attributes mockAttributes;

    // concrete instance under test
    SequenceNumberGeneratorAction action;

    // -----------------------------------------------------------------------
    private static final class ArgumentsHolder {

        final String name;

        final String classAttribute;

        final boolean expectedResult;

        final String description;

        ArgumentsHolder(String name, String classAttribute, boolean expectedResult, String description) {
            this.name = name;
            this.classAttribute = classAttribute;
            this.expectedResult = expectedResult;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The class under test does not need any special construction.
        action = new SequenceNumberGeneratorAction();
    }

    /**
     * Creates a mock {@link Attributes} that returns the supplied value for
     *  {@code getValue("class")} (or throws if {@code throwOnGet} is true).
     */
    private Attributes mockAttributes(String classValue, boolean throwOnGet) {
        Attributes attrs = mock(Attributes.class);
        if (throwOnGet) {
            lenient().when(attrs.getValue("class")).thenThrow(new RuntimeException("boom"));
        } else {
            lenient().when(attrs.getValue("class")).thenReturn(classValue);
        }
        return attrs;
    }

    /**
     * Supplies the data for the parameterised test that checks the normal
     *  true/false outcomes based on the content of the {@code class}
     *  attribute.
     */
    private static Stream<ArgumentsHolder> validPreconditionsProvider() {
        return Stream.of(// group: Valid Preconditions – class attribute correctly supplied
        new ArgumentsHolder("sequenceNumberGenerator", "ch.qos.logback.core.util.SequenceNumberGenerator", true, "valid fully‑qualified class name → true"), new ArgumentsHolder("mySeqGen", "org.example.MySeqGen", true, "different valid class name → true"), // group: Valid Preconditions – missing class attribute
        new ArgumentsHolder("sequenceNumberGenerator", null, false, "missing class attribute → false"), // group: Valid Preconditions – empty class attribute
        new ArgumentsHolder("sequenceNumberGenerator", "", false, "empty class attribute → false"), // group: Valid Preconditions – whitespace class attribute
        new ArgumentsHolder("sequenceNumberGenerator", "   ", false, "whitespace only → false"), // group: Valid Preconditions – invalid class name (non‑loadable)
        new ArgumentsHolder("sequenceNumberGenerator", "com.nonexistent.FakeGenerator", false, "non‑loadable class → false"));
    }

    @Test
    void validPreconditions_returnsTrueWhenValidatorIsValid() {
        // GIVEN
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // The validator should report a valid state.
            when(mock.isValid()).thenReturn(true);
            // validateClassAttribute does nothing (just verify call).
            doAnswer(invocation -> null).when(mock).validateClassAttribute();
        })) {
            // WHEN
            boolean result = action.validPreconditions(mockContext, "someName", mockAttributes);
            // THEN
            assertTrue(result, "Method should return true when validator.isValid() is true");
            // Verify that exactly one PreconditionValidator was created with the expected arguments.
            assertEquals(1, mocked.constructed().size(), "A single PreconditionValidator instance should be constructed");
            PreconditionValidator validator = mocked.constructed().get(0);
            verify(validator).validateClassAttribute();
            verify(validator).isValid();
        }
    }

    @Test
    void validPreconditions_returnsFalseWhenValidatorIsInvalid() {
        // GIVEN
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            when(mock.isValid()).thenReturn(false);
            doAnswer(invocation -> null).when(mock).validateClassAttribute();
        })) {
            // WHEN
            boolean result = action.validPreconditions(mockContext, "anotherName", mockAttributes);
            // THEN
            assertFalse(result, "Method should return false when validator.isValid() is false");
            // Verify construction and interactions.
            assertEquals(1, mocked.constructed().size(), "A single PreconditionValidator instance should be constructed");
            PreconditionValidator validator = mocked.constructed().get(0);
            verify(validator).validateClassAttribute();
            verify(validator).isValid();
        }
    }

    /**
     * Parameterised test that covers the *happy* and *unhappy* boolean
     * outcomes when the {@code class} attribute is present (or not) and
     * contains a valid/invalid value.
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("validPreconditionsProvider")
    void validPreconditions_booleanOutcome(ArgumentsHolder args) {
        // GIVEN
        Attributes attrs = mockAttributes(args.classAttribute, false);
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // The validator should behave according to the expectation.
            when(mock.isValid()).thenReturn(args.expectedResult);
            // validateClassAttribute is a no‑op for this test.
            doAnswer(invocation -> null).when(mock).validateClassAttribute();
        })) {
            // WHEN
            boolean result = action.validPreconditions(mockContext, args.name, attrs);
            // THEN
            assertEquals(args.expectedResult, result, "validPreconditions should return " + args.expectedResult);
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator must be instantiated");
            PreconditionValidator validator = mocked.constructed().get(0);
            verify(validator).validateClassAttribute();
            verify(validator).isValid();
        }
    }

    /**
     * Group: Exception – null name argument.
     * The validator is expected to throw {@link IllegalArgumentException}
     * when the supplied element name is {@code null}.
     */
    @Test
    void validPreconditions_throwsIllegalArgumentExceptionWhenNameIsNull() {
        // GIVEN
        Attributes attrs = mockAttributes("ch.qos.logback.core.util.SequenceNumberGenerator", false);
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // Simulate validator detecting a null name.
            doThrow(new IllegalArgumentException("name is null")).when(mock).validateClassAttribute();
        })) {
            // WHEN / THEN
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> action.validPreconditions(mockContext, null, attrs), "Expected IllegalArgumentException for null name");
            assertTrue(ex.getMessage().contains("null"));
            assertEquals(1, mocked.constructed().size(), "Validator must still be constructed before the exception");
        }
    }

    /**
     * Group: Exception – null Attributes argument (expected NPE).
     * The validator will try to read the attribute and therefore throws
     * {@link NullPointerException}.
     */
    @Test
    void validPreconditions_throwsNullPointerExceptionWhenAttributesIsNull() {
        // GIVEN
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // Simulate NPE when validator accesses a null Attributes.
            doThrow(new NullPointerException("attributes is null")).when(mock).validateClassAttribute();
        })) {
            // WHEN / THEN
            NullPointerException ex = assertThrows(NullPointerException.class, () -> action.validPreconditions(mockContext, "sequenceNumberGenerator", null), "Expected NullPointerException for null Attributes");
            assertTrue(ex.getMessage().contains("null"));
            assertEquals(1, mocked.constructed().size(), "Validator must be constructed before the exception");
        }
    }

    /**
     * Group: Exception – null SaxEventInterpretationContext argument.
     * The validator uses the context and throws {@link NullPointerException}
     * when it is {@code null}.
     */
    @Test
    void validPreconditions_throwsNullPointerExceptionWhenContextIsNull() {
        // GIVEN
        Attributes attrs = mockAttributes("ch.qos.logback.core.util.SequenceNumberGenerator", false);
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doThrow(new NullPointerException("context is null")).when(mock).validateClassAttribute();
        })) {
            // WHEN / THEN
            NullPointerException ex = assertThrows(NullPointerException.class, () -> action.validPreconditions(null, "sequenceNumberGenerator", attrs), "Expected NullPointerException for null SaxEventInterpretationContext");
            assertTrue(ex.getMessage().contains("null"));
            assertEquals(1, mocked.constructed().size(), "Validator must be constructed before the exception");
        }
    }

    /**
     * Group: Exception – Attributes throws RuntimeException on getValue.
     * The {@code Attributes} mock throws a {@link RuntimeException} when the
     * validator asks for the {@code class} attribute. The exception must
     * propagate out of {@code validPreconditions}.
     */
    @Test
    void validPreconditions_propagatesRuntimeExceptionFromAttributes() {
        // GIVEN
        Attributes attrs = mockAttributes("ch.qos.logback.core.util.SequenceNumberGenerator", true);
        // No special behaviour for the validator – we only need it to call
        // validateClassAttribute(), which will trigger the exception.
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // When validateClassAttribute() is invoked, delegate to the
            // real attribute mock (which throws).
            doAnswer(invocation -> {
                // will throw
                attrs.getValue("class");
                return null;
            }).when(mock).validateClassAttribute();
        })) {
            // WHEN / THEN
            RuntimeException ex = assertThrows(RuntimeException.class, () -> action.validPreconditions(mockContext, "sequenceNumberGenerator", attrs), "Expected RuntimeException from Attributes#getValue");
            assertEquals("boom", ex.getMessage());
            assertEquals(1, mocked.constructed().size(), "Validator must be constructed before the exception");
        }
    }

    /**
     * Group: Exception – validator throws IllegalStateException for malformed
     * class name.
     */
    @Test
    void validPreconditions_throwsIllegalStateExceptionForMalformedClassName() {
        // GIVEN
        Attributes attrs = mockAttributes("123InvalidClassName", false);
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // Simulate the validator detecting a malformed name.
            doThrow(new IllegalStateException("malformed class name")).when(mock).validateClassAttribute();
        })) {
            // WHEN / THEN
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> action.validPreconditions(mockContext, "sequenceNumberGenerator", attrs), "Expected IllegalStateException for malformed class name");
            assertTrue(ex.getMessage().contains("malformed"));
            assertEquals(1, mocked.constructed().size(), "Validator must be constructed before the exception");
        }
    }
}
