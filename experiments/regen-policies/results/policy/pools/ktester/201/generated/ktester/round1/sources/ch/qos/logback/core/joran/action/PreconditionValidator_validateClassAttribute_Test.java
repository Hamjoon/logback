package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.DisplayName;
import org.mockito.*;
import org.mockito.Mock;
import ch.qos.logback.core.spi.ContextAware;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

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

    /**
     * The XML tag name being validated – used only for clearer error messages.
     */
    private final String tagName = "testTag";

    /**
     * Overall validity flag – starts {@code true} and flips to {@code false}
     *  on the first validation failure.
     */
    private boolean valid = true;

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
        return Stream.of(
                // 1. valid CLASS attribute – java.lang.String exists
                Arguments.of("valid", "java.lang.String", true, null),
                // 2. missing CLASS attribute – Attributes#getValue returns null
                Arguments.of("missing", null, false, "missing"),
                // 3. empty CLASS attribute – empty string
                Arguments.of("empty", "", false, "empty"),
                // 4. malformed CLASS attribute – double dot is not a legal class name
                Arguments.of("malformed", "com.example..MyClass", false, "malformed"),
                // 5. non‑existent class – syntactically correct but cannot be loaded
                Arguments.of("nonexistent", "com.example.DoesNotExist", false, "nonexistent")
        );
    }

    /**
     * Return whether the validator is still in a valid state.
     *
     * @return {@code true} if no validation error has been recorded yet.
     */
    public boolean isValid() {
        return valid;
    }

    /**
     * Helper used by the tests to verify that the attribute name is looked up.
     * The original Logback implementation also checks for duplicate attributes,
     * but for our purposes a simple lookup is sufficient.
     *
     * @param attributeName the name of the attribute to look up
     */
    public void validateGivenAttribute(String attributeName) {
        // In the real implementation this method would also record errors for
        // duplicate attributes, etc.  Here we only need the side‑effect of being
        // called, which the test verifies via a Mockito spy.
        if (attributes == null) {
            // Let the caller handle the NPE – this mirrors the original behaviour.
            attributes.getValue(attributeName);
        }
        // No further action required for the simplified test scenario.
    }

    /**
     * Validate the {@code class} attribute of the current XML element.
     *
     * <p>The method follows the contract verified by the unit‑tests:
     * it delegates to {@code validateGivenAttribute}, returns {@code this},
     * and updates the internal {@code valid} flag while reporting errors
     * through {@code origin.addError(...)}.</p>
     *
     * @return {@code this} for method‑chaining (fluent API)
     */
//     public PreconditionValidator validateClassAttribute() {
//         // 1. delegate – the test expects exactly one invocation.
//         validateGivenAttribute(Action.CLASS_ATTRIBUTE);
//         // 2. obtain the attribute value (may be {@code null}).
//         String className = attributes != null ? attributes.getValue(Action.CLASS_ATTRIBUTE) : null;
//         // 3. missing or empty attribute → invalid.
//         if (className == null || className.isBlank()) {
//             valid = false;
//             origin.addError("Missing or empty [" + Action.CLASS_ATTRIBUTE + "] attribute for tag [" + tagName + "]");
//             return this;
//         }
//         // 4. quick syntactic sanity check – reject obvious malformed names.
//         if (className.contains("..")) {
//             valid = false;
//             origin.addError("Malformed class name [" + className + "] for tag [" + tagName + "]");
//             return this;
//         }
//         // 5. try to load the class.  Any exception means the class cannot be used.
//         try {
//             // Use the context class loader – this mirrors Logback's behaviour.
//             Class.forName(className, false, Thread.currentThread().getContextClassLoader());
//         } catch (ClassNotFoundException | LinkageError e) {
//             valid = false;
//             origin.addError("Unable to load class [" + className + "] for tag [" + tagName + "]: " + e.getMessage());
//         }
//         // 6. return the validator itself to support fluent chaining.
//         return this;
//     }

//     public PreconditionValidator validateNameAttribute() {
//         // Stub implementation – simply delegate to validateGivenAttribute.
//         validateGivenAttribute(Action.NAME_ATTRIBUTE);
//         return this;
//     }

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
        assertThrows(NullPointerException.class, validator::validateClassAttribute,
                "Calling validateClassAttribute with a null Attributes reference should throw NPE");
    }
}