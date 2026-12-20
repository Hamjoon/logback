package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SequenceNumberGeneratorAction_validPreconditions_Test {

    // ---------- System Under Test ----------
    private SequenceNumberGeneratorAction action;

    // ---------- Collaborators ----------
    @Mock
    private Context mockContext;

    @Mock
    private SaxEventInterpreter mockSaxEventInterpreter;

    @Mock
    private Attributes mockAttributes;

    // ---------- Test Fixtures ----------
    private SaxEventInterpretationContext seic;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the action (the class under test)
        action = new SequenceNumberGeneratorAction();
        // Build a minimal interpretation context using mocked dependencies
        seic = new SaxEventInterpretationContext(mockContext, mockSaxEventInterpreter);
    }

    /**
     * Parameter provider that mirrors the JSON test cases.
     */
    private static Stream<Arguments> provideValidPreconditionsCases() {
        // Helper to create a mock Attributes that returns the supplied class value
        // for the "class" attribute, or null if the map does not contain it.
        java.util.function.Function<String, Attributes> attrFactory = classValue -> {
            if (classValue == null) {
                // Caller wants a real null Attributes reference
                return null;
            }
            Attributes attrs = mock(Attributes.class);
            when(attrs.getValue("class")).thenReturn(classValue);
            return attrs;
        };
        return Stream.of(// 1. All pre‑conditions satisfied – valid class attribute
        Arguments.of("mockSeicValid", "sequenceNumberGenerator", attrFactory.apply("ch.qos.logback.core.util.SequenceNumberGenerator"), true, "All pre‑conditions satisfied – the 'class' attribute is present and refers to a real class that implements the required SequenceNumberGenerator interface."), // 2. Missing class attribute
        Arguments.of("mockSeicValid", "sequenceNumberGenerator", attrFactory.apply(null), false, "The 'class' attribute is missing entirely."), // 3. Empty class attribute
        Arguments.of("mockSeicValid", "sequenceNumberGenerator", attrFactory.apply(""), false, "The 'class' attribute is present but empty."), // 4. Non‑existent class
        Arguments.of("mockSeicValid", "sequenceNumberGenerator", attrFactory.apply("com.example.NonExistent"), false, "The 'class' attribute points to a non‑existent class."), // 5. Class does not implement SequenceNumberGenerator
        Arguments.of("mockSeicValid", "sequenceNumberGenerator", attrFactory.apply("java.lang.String"), false, "The 'class' attribute refers to a class that exists but does not implement the required SequenceNumberGenerator interface."), // 6. Attributes object is null
        Arguments.of("mockSeicValid", "sequenceNumberGenerator", null, false, "Attributes object is null."), // 7. Interpretation context (seic) is null
        Arguments.of(null, "sequenceNumberGenerator", attrFactory.apply("ch.qos.logback.core.util.SequenceNumberGenerator"), false, "Interpretation context (seic) is null."), // 8. Element name is null
        Arguments.of("mockSeicValid", null, attrFactory.apply("ch.qos.logback.core.util.SequenceNumberGenerator"), false, "The element name is null."));
    }

    @Test
    void validPreconditions_returnsTrue_whenValidatorIsValid() {
        // GIVEN – a constructor‑mocked PreconditionValidator that reports a valid state
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, context) -> {
            // No need to stub validateClassAttribute – we only need to verify that it was called.
            when(mock.isValid()).thenReturn(true);
        })) {
            // WHEN – the method under test is invoked
            boolean result = action.validPreconditions(seic, "sequenceNumberGenerator", mockAttributes);
            // THEN – the result reflects the validator's state and the validator was exercised correctly
            assertTrue(result, "validPreconditions should return true when the validator reports a valid state");
            // Verify that exactly one PreconditionValidator was created with the expected arguments
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator instance should be constructed");
            PreconditionValidator validatorInstance = mocked.constructed().get(0);
            verify(validatorInstance).validateClassAttribute();
            verify(validatorInstance).isValid();
        }
    }

    @Test
    void validPreconditions_returnsFalse_whenValidatorIsInvalid() {
        // GIVEN – a constructor‑mocked PreconditionValidator that reports an invalid state
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, context) -> {
            // No need to stub validateClassAttribute – we only need to verify that it was called.
            when(mock.isValid()).thenReturn(false);
        })) {
            // WHEN
            boolean result = action.validPreconditions(seic, "sequenceNumberGenerator", mockAttributes);
            // THEN
            assertFalse(result, "validPreconditions should return false when the validator reports an invalid state");
            // Verify interaction with the mocked validator
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator instance should be constructed");
            PreconditionValidator validatorInstance = mocked.constructed().get(0);
            verify(validatorInstance).validateClassAttribute();
            verify(validatorInstance).isValid();
        }
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("provideValidPreconditionsCases")
    void validPreconditions_behaviourAccordingToPreconditionValidator(Object seicPlaceholder, String name, Attributes attributes, boolean expectedResult, String description) {
        // Resolve the actual SaxEventInterpretationContext instance.
        SaxEventInterpretationContext actualSeic = (seicPlaceholder == null) ? null : this.seic;
        // Mock the construction of PreconditionValidator so that we can control its behaviour
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // We only need to control the outcome of isValid().
            when(mock.isValid()).thenReturn(expectedResult);
        })) {
            // Exercise the method under test.
            boolean result = action.validPreconditions(actualSeic, name, attributes);
            // Verify the outcome matches the expectation defined in the JSON.
            assertEquals(expectedResult, result, () -> "validPreconditions should return " + expectedResult + " – " + description);
            // Verify that exactly one PreconditionValidator was instantiated and that the two expected
            // interactions took place.
            assertEquals(1, mocked.constructed().size(), "A single PreconditionValidator instance must be created per call");
            PreconditionValidator validatorInstance = mocked.constructed().get(0);
            verify(validatorInstance).validateClassAttribute();
            verify(validatorInstance).isValid();
        }
    }
}
