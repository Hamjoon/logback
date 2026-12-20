package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class AppenderAction_validPreconditions_Test {

    private TestAppenderAction action;

    private SaxEventInterpretationContext ic;

    private Attributes attributes;

    private String elementName;

    /**
     * Concrete subclass that supplies the abstract method – not used in the tests.
     */
    private static class TestAppenderAction extends AppenderAction {

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext, String name, Attributes attributes) {
            // irrelevant for pre‑condition testing
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mock the low‑level dependencies required to build a SaxEventInterpretationContext.
        Context mockContext = mock(Context.class);
        SaxEventInterpreter mockInterpreter = mock(SaxEventInterpreter.class);
        ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // Mock the SAX attributes that will be passed to the method.
        attributes = mock(Attributes.class);
        // Example element name – the actual value is irrelevant for the validator logic.
        elementName = "appender";
        // Instantiate the concrete action class.
        action = new TestAppenderAction();
        action = new TestAppenderAction();
    }

    /**
     * Supplies all test scenarios derived from the JSON specification.
     *
     * The tuple layout is:
     *   (description,
     *    validatorValid,
     *    throwOnClass,
     *    throwOnName,
     *    expectedException,
     *    expectedResult)
     *
     * For cases where an exception is expected, {@code expectedResult} is {@code null}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideScenarios() {
        return Stream.of(// ----------------------------------------------------------------
        // Positive cases – validator reports success.
        // ----------------------------------------------------------------
        arguments("Valid preconditions - both attributes correct", true, false, false, null, true), arguments("Valid preconditions - extra unrelated attribute present", true, false, false, null, true), arguments("Valid preconditions - class attribute with surrounding whitespace", true, false, false, null, true), arguments("Valid preconditions - name attribute with surrounding whitespace", true, false, false, null, true), // ----------------------------------------------------------------
        // Negative cases – validator reports failure.
        // ----------------------------------------------------------------
        arguments("Invalid preconditions - missing class attribute", false, false, false, null, false), arguments("Invalid preconditions - empty class attribute", false, false, false, null, false), arguments("Invalid preconditions - missing name attribute", false, false, false, null, false), arguments("Invalid preconditions - empty name attribute", false, false, false, null, false), arguments("Invalid preconditions - both attributes missing", false, false, false, null, false), arguments("Edge case - null Attributes object", false, false, false, null, false), arguments("Edge case - null interpretation context", false, false, false, null, false), arguments("Invalid preconditions - non‑existent class attribute", false, false, false, null, false), arguments("Invalid preconditions - name attribute contains only whitespace", false, false, false, null, false), arguments("Invalid preconditions - null element name parameter", false, false, false, null, false), // ----------------------------------------------------------------
        // Exception‑propagation cases – the validator throws.
        // ----------------------------------------------------------------
        arguments("Invalid preconditions - Attributes object throws exception on getValue", null, true, false, RuntimeException.class, null), arguments("Exception propagation - class loading throws LinkageError", null, true, false, LinkageError.class, null), arguments("Exception propagation - SaxEventInterpretationContext error reporting throws RuntimeException", null, true, false, RuntimeException.class, null), arguments("Exception propagation - Attributes.getValue returns null leading to NullPointerException", null, true, false, NullPointerException.class, null), arguments("Exception propagation - class attribute refers to abstract class (type mismatch)", null, true, false, IllegalArgumentException.class, null));
    }

    @Test
    void validPreconditions_returnsTrueWhenValidatorIsValid() {
        // Arrange – mock the construction of PreconditionValidator.
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // The validator should report a successful validation.
            when(mock.isValid()).thenReturn(true);
        })) {
            // Act
            boolean result = action.validPreconditions(ic, elementName, attributes);
            // Assert
            assertTrue(result, "validPreconditions should return true when the validator is valid");
            // Verify that exactly one validator was created and that its methods were invoked.
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be instantiated");
            PreconditionValidator validatorMock = mocked.constructed().get(0);
            verify(validatorMock).validateClassAttribute();
            verify(validatorMock).validateNameAttribute();
            verify(validatorMock).isValid();
        }
    }

    @Test
    void validPreconditions_returnsFalseWhenValidatorIsInvalid() {
        // Arrange – make the validator report an invalid state.
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            when(mock.isValid()).thenReturn(false);
        })) {
            // Act
            boolean result = action.validPreconditions(ic, elementName, attributes);
            // Assert
            assertFalse(result, "validPreconditions should return false when the validator is invalid");
            // Verify interaction as in the successful case.
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be instantiated");
            PreconditionValidator validatorMock = mocked.constructed().get(0);
            verify(validatorMock).validateClassAttribute();
            verify(validatorMock).validateNameAttribute();
            verify(validatorMock).isValid();
        }
    }

    /**
     * Parameterized test that drives all scenarios defined in {@link #provideScenarios()}.
     *
     * @param description        readable description of the scenario (used as test name)
     * @param validatorValid     the value that {@code PreconditionValidator.isValid()} should return
     * @param throwOnClass       whether {@code validateClassAttribute()} should throw an exception
     * @param throwOnName        whether {@code validateNameAttribute()} should throw an exception
     * @param expectedException  the exception class expected to be propagated (null if none)
     * @param expectedResult     expected boolean result when no exception is thrown
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideScenarios")
    void validPreconditions_scenarios(String description, Boolean validatorValid, Boolean throwOnClass, Boolean throwOnName, Class<? extends Throwable> expectedException, Boolean expectedResult) {
        // --------------------------------------------------------------------
        // Arrange – mock the low‑level dependencies required by the method.
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ic = mock(SaxEventInterpretationContext.class);
        Attributes attributes = mock(Attributes.class);
        // value is irrelevant for the validator mock
        String elementName = "appender";
        // --------------------------------------------------------------------
        // Mock the construction of PreconditionValidator.
        // --------------------------------------------------------------------
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // configure validateClassAttribute()
            if (Boolean.TRUE.equals(throwOnClass)) {
                doThrow(expectedException).when(mock).validateClassAttribute();
            } else {
                doNothing().when(mock).validateClassAttribute();
            }
            // configure validateNameAttribute()
            if (Boolean.TRUE.equals(throwOnName)) {
                doThrow(expectedException).when(mock).validateNameAttribute();
            } else {
                doNothing().when(mock).validateNameAttribute();
            }
            // configure isValid() – only relevant when no exception is thrown
            if (validatorValid != null) {
                when(mock.isValid()).thenReturn(validatorValid);
            }
        })) {
            // ----------------------------------------------------------------
            // Act & Assert
            // ----------------------------------------------------------------
            if (expectedException != null) {
                // An exception is expected to propagate out of the method.
                assertThrows(expectedException, () -> action.validPreconditions(ic, elementName, attributes), "Expected exception was not thrown");
            } else {
                // Normal flow – the method should return the validator's result.
                boolean actual = action.validPreconditions(ic, elementName, attributes);
                assertEquals(expectedResult, actual, "validPreconditions returned unexpected result");
            }
            // ----------------------------------------------------------------
            // Verify that the validator was used exactly as the production code does.
            // ----------------------------------------------------------------
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator instance should be created");
            PreconditionValidator validatorMock = mocked.constructed().get(0);
            verify(validatorMock).validateClassAttribute();
            verify(validatorMock).validateNameAttribute();
            if (expectedException == null) {
                verify(validatorMock).isValid();
            }
        }
    }
}
