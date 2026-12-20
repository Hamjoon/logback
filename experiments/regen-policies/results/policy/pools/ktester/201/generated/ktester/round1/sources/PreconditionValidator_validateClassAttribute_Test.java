package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import ch.qos.logback.core.spi.ContextAware;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_validateClassAttribute_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    ContextAware // the ContextAware passed to the constructor
    origin;

    @Mock
    Context // returned by origin.getContext()
    context;

    @Mock
    SaxEventInterpreter // needed for SaxEventInterpretationContext ctor
    saxEventInterpreter;

    @Mock
    Attributes // attribute map supplied to the validator
    attributes;

    // ----- Objects under test ------------------------------------------------
    SaxEventInterpretationContext seic;

    // real instance created with the constructor
    PreconditionValidator validator;

    // spy that lets us verify internal calls
    PreconditionValidator spyValidator;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock behaviour required for the constructor.
        when(origin.getContext()).thenReturn(context);
        // Create a real SaxEventInterpretationContext – it has no side‑effects for this test.
        seic = new SaxEventInterpretationContext(context, saxEventInterpreter);
        // Build the concrete validator instance.
        validator = new PreconditionValidator(origin, seic, "testTag", attributes);
        // Spy on the concrete instance so we can verify that validateGivenAttribute is invoked.
        spyValidator = spy(validator);
        // No stubbing of validateGivenAttribute – we want the real method to run
        // while still being able to verify that it was called.
    }

    /**
     * Returns a stream of arguments for the parameterised test covering the first five cases.
     */
    private static Stream<Arguments> provideValidAndInvalidScenarios() {
        return Stream.of(// 1. valid CLASS attribute – java.lang.String exists
        Arguments.of("valid", "java.lang.String", true, null), // 2. missing CLASS attribute – Attributes#getValue returns null
        Arguments.of("missing", null, false, "missing"), // 3. empty CLASS attribute – empty string
        Arguments.of("empty", "", false, "empty"), // 4. malformed CLASS attribute – double dot is not a legal class name
        Arguments.of("malformed", "com.example..MyClass", false, "malformed"), // 5. non‑existent class – syntactically correct but cannot be loaded
        Arguments.of("nonexistent", "com.example.DoesNotExist", false, "nonexistent"));
    }

    // -----------------------------------------------------------------------
    @Test
    void validateClassAttribute_callsValidateGivenAttributeWithClassAttribute_andReturnsSelf() {
        // WHEN
        PreconditionValidator result = spyValidator.validateClassAttribute();
        // THEN
        // Verify that the helper method was called exactly once with the expected constant.
        verify(spyValidator, times(1)).validateGivenAttribute(Action.CLASS_ATTRIBUTE);
        // The method should return the same instance (fluent API).
        assertSame(spyValidator, result, "validateClassAttribute should return the same validator instance");
    }

    /**
     * Parameterised test that exercises {@code validateClassAttribute()} for the
     * five scenarios described above.
     *
     * @param caseName   a readable identifier for the scenario (used only for test naming)
     * @param attrValue  the value that the mocked {@link Attributes} will return for {@code Action.CLASS_ATTRIBUTE}
     * @param expectValid whether the validator is expected to stay valid after validation
     * @param errorKind  a short token identifying the expected error type (null for the valid case)
     */
    @ParameterizedTest(name = "[{index}] {0} CLASS attribute")
    @MethodSource("provideValidAndInvalidScenarios")
    void validateClassAttribute_variousScenarios(String caseName, String attrValue, boolean expectValid, String errorKind) {
        // ----------------------------------------------------------------- arrange
        // Stub the attribute lookup for the CLASS attribute.
        when(attributes.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(attrValue);
        // ------------------------------------------------------------------- act
        PreconditionValidator result = spyValidator.validateClassAttribute();
        // ------------------------------------------------------------------- assert
        // The method must return the same instance (fluent API contract).
        assertSame(spyValidator, result, "validateClassAttribute should return the same validator instance");
        // Verify the overall validity flag.
        assertEquals(expectValid, spyValidator.isValid(), "Validator validity does not match expectation for case: " + caseName);
        // For the invalid cases we also want to make sure an error was recorded.
        if (!expectValid) {
            // The concrete implementation records errors via ContextAwareBase.addError().
            // We verify that the origin (ContextAware) received an error message.
            verify(origin, atLeastOnce()).addError(anyString());
        } else {
            // No error should be added for the valid case.
            verify(origin, never()).addError(anyString());
        }
        // Verify that the internal delegating method was invoked exactly once.
        verify(spyValidator, times(1)).validateGivenAttribute(Action.CLASS_ATTRIBUTE);
    }

    // --------------------------------------------------------------------- null‑attributes case
    @Test
    @DisplayName("validateClassAttribute – null Attributes object → NullPointerException")
    void validateClassAttribute_nullAttributes_throwsNPE() throws Exception {
        // ----------------------------------------------------------------- arrange
        // Replace the package‑private 'attributes' field with null via reflection.
        Field attrField = PreconditionValidator.class.getDeclaredField("attributes");
        attrField.setAccessible(true);
        attrField.set(validator, null);
        // ------------------------------------------------------------------- act / assert
        assertThrows(NullPointerException.class, validator::validateClassAttribute, "Calling validateClassAttribute with a null Attributes reference should throw NPE");
    }
}
