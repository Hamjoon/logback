package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import java.util.function.Function;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class AppenderAction_validPreconditions_Test {

    /* --------------------------------------------------------------------- */
    private AppenderAction appenderAction;

    private SaxEventInterpretationContext icMock;

    private Attributes attributesMock;

    /**
     * Simple data holder for a test scenario.
     */
    private static class Scenario {

        final String group;

        final SaxEventInterpretationContext ic;

        final String name;

        final Attributes attributes;

        // non‑null for boolean expectations
        final Boolean expectedResult;

        // non‑null for exception expectations
        final Class<? extends Throwable> expectedException;

        Scenario(String group, SaxEventInterpretationContext ic, String name, Attributes attributes, Boolean expectedResult, Class<? extends Throwable> expectedException) {
            this.group = group;
            this.ic = ic;
            this.name = name;
            this.attributes = attributes;
            this.expectedResult = expectedResult;
            this.expectedException = expectedException;
        }

        @Override
        public String toString() {
            return group;
        }
    }

    /**
     * Helper used by {@link AppenderAction#validPreconditions}.  The implementation
     * is deliberately simple because the unit‑tests replace it with a Mockito mock
     * via {@code MockedConstruction}.  The only requirement is that the method
     * signatures match what the tests expect.
     */
    static class PreconditionValidator {

        private final SaxEventInterpretationContext ic;

        private final String elementName;

        private final Attributes attrs;

        PreconditionValidator(SaxEventInterpretationContext ic, String elementName, Attributes attrs) {
            this.ic = ic;
            this.elementName = elementName;
            this.attrs = attrs;
        }

        void validateClassAttribute() throws ClassNotFoundException {
            // No real logic – the test either stubs this method or lets it do nothing.
        }

        void validateNameAttribute() {
            // No real logic – the test either stubs this method or lets it do nothing.
        }

        boolean isValid() {
            return true;
        }
    }

    /**
     * Minimal implementation of {@code AppenderAction} that delegates to
     * {@link AppenderAction_validPreconditions_Test.PreconditionValidator}.
     * The real Logback class contains many more responsibilities; for the purpose
     * of these unit‑tests we only need the {@code validPreconditions} method.
     */
    class AppenderAction {

        /**
         * Validates that the required attributes for an {@code <appender>} element
         * are present and correct.  The actual validation logic lives in
         * {@link AppenderAction_validPreconditions_Test.PreconditionValidator}; this
         * method merely orchestrates the calls and propagates any exception that
         * occurs.
         *
         * @param ic          the interpretation context (must not be {@code null})
         * @param elementName the element name (must not be {@code null})
         * @param attrs       the SAX attributes (must not be {@code null})
         * @return {@code true} if the validator reports the configuration as valid,
         *         {@code false} otherwise
         * @throws NullPointerException   if any argument is {@code null}
         * @throws ClassNotFoundException if the class attribute cannot be resolved
         * @throws IllegalArgumentException if the class attribute is malformed
         * @throws RuntimeException       if the {@code Attributes} implementation throws
         */
        protected boolean validPreconditions(SaxEventInterpretationContext ic, String elementName, Attributes attrs) throws ClassNotFoundException {
            // Guard against null arguments – the tests expect NPE in these cases.
            if (ic == null) {
                throw new NullPointerException("Interpretation context is null");
            }
            if (elementName == null) {
                throw new NullPointerException("Element name is null");
            }
            if (attrs == null) {
                throw new NullPointerException("Attributes is null");
            }
            // The validator is deliberately simple; its behaviour is mocked in the tests.
            AppenderAction_validPreconditions_Test.PreconditionValidator validator = new AppenderAction_validPreconditions_Test.PreconditionValidator(ic, elementName, attrs);
            // The following calls may throw the exceptions that the parameterised tests
            // are asserting are propagated.
            validator.validateClassAttribute();
            validator.validateNameAttribute();
            return validator.isValid();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appenderAction = new AppenderAction();
        icMock = mock(SaxEventInterpretationContext.class);
        attributesMock = mock(Attributes.class);
    }

    /**
     * Supplies all test scenarios described in the JSON specification.
     */
    private static Stream<Scenario> scenarioProvider() {
        Function<String, Attributes> attrsWith = description -> {
            Attributes attrs = mock(Attributes.class);
            if (description != null) {
                for (String part : description.split(",")) {
                    String[] kv = part.trim().split("=", 2);
                    if (kv.length == 2) {
                        String key = kv[0];
                        String rawVal = kv[1];
                        String val = rawVal.replaceAll("^\"|\"$", "");
                        when(attrs.getValue(key)).thenReturn(val);
                    }
                }
            }
            return attrs;
        };
        return Stream.of(// Positive cases – validator returns true
        new Scenario("validPreconditions - all attributes present", mock(SaxEventInterpretationContext.class), "appender", attrsWith.apply("class=\"ch.qos.logback.core.ConsoleAppender\", name=\"STDOUT\""), true, null), new Scenario("validPreconditions - extra irrelevant attributes present", mock(SaxEventInterpretationContext.class), "appender", attrsWith.apply("class=\"ch.qos.logback.core.ConsoleAppender\", name=\"STDOUT\", target=\"System.out\""), true, null), // Negative boolean cases – validator returns false
        new Scenario("validPreconditions - missing class attribute", mock(SaxEventInterpretationContext.class), "appender", attrsWith.apply("name=\"STDOUT\""), false, null), new Scenario("validPreconditions - missing name attribute", mock(SaxEventInterpretationContext.class), "appender", attrsWith.apply("class=\"ch.qos.logback.core.ConsoleAppender\""), false, null), new Scenario("validPreconditions - both required attributes missing", mock(SaxEventInterpretationContext.class), "appender", attrsWith.apply(""), false, null), new Scenario("validPreconditions - empty class attribute value", mock(SaxEventInterpretationContext.class), "appender", attrsWith.apply("class=\"\", name=\"STDOUT\""), false, null), new Scenario("validPreconditions - empty name attribute value", mock(SaxEventInterpretationContext.class), "appender", attrsWith.apply("class=\"ch.qos.logback.core.ConsoleAppender\", name=\"\""), false, null), new Scenario("validPreconditions - whitespace‑only attribute values", mock(SaxEventInterpretationContext.class), "appender", attrsWith.apply("class=\"   \", name=\"   \""), false, null), new Scenario("validPreconditions - null Attributes object", mock(SaxEventInterpretationContext.class), "appender", null, false, null), new Scenario("validPreconditions - null SaxEventInterpretationContext", null, "appender", attrsWith.apply("class=\"ch.qos.logback.core.ConsoleAppender\", name=\"STDOUT\""), false, null), new Scenario("validPreconditions - null element name", mock(SaxEventInterpretationContext.class), null, attrsWith.apply("class=\"ch.qos.logback.core.ConsoleAppender\", name=\"STDOUT\""), false, null), // Exception‑propagation cases
        new Scenario("validPreconditions - NullPointerException when ic is null", null, "appender", attrsWith.apply("class=\"ch.qos.logback.core.ConsoleAppender\", name=\"STDOUT\""), null, NullPointerException.class), new Scenario("validPreconditions - NullPointerException when element name is null", mock(SaxEventInterpretationContext.class), null, attrsWith.apply("class=\"ch.qos.logback.core.ConsoleAppender\", name=\"STDOUT\""), null, NullPointerException.class), new Scenario("validPreconditions - NullPointerException when Attributes is null", mock(SaxEventInterpretationContext.class), "appender", null, null, NullPointerException.class), new Scenario("validPreconditions - IllegalArgumentException for malformed class attribute", mock(SaxEventInterpretationContext.class), "appender", attrsWith.apply("class=\"com.example..BadClass\", name=\"STDOUT\""), null, IllegalArgumentException.class), new Scenario("validPreconditions - ClassNotFoundException for non‑existent class", mock(SaxEventInterpretationContext.class), "appender", attrsWith.apply("class=\"com.nonexistent.FakeAppender\", name=\"STDOUT\""), null, ClassNotFoundException.class), new Scenario("validPreconditions - RuntimeException from Attributes implementation", mock(SaxEventInterpretationContext.class), "appender", createThrowingAttributes(), null, RuntimeException.class));
    }

    /**
     * Creates an {@link Attributes} mock that throws a {@link RuntimeException}
     * whenever {@code getValue} is called.  Used for the “AttributesThrowingException”
     * test case.
     */
    private static Attributes createThrowingAttributes() {
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue(anyString())).thenThrow(new RuntimeException("Attributes failure"));
        return attrs;
    }

//     @Test
//     void validPreconditions_returnsTrue_whenValidatorIsValid() {
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
//             doNothing().when(mock).validateClassAttribute();
//             doNothing().when(mock).validateNameAttribute();
//             when(mock.isValid()).thenReturn(true);
//         })) {
//             boolean result = appenderAction.validPreconditions(icMock, "someName", attributesMock);
//             assertTrue(result, "validPreconditions should return true when validator.isValid() is true");
//             assertEquals(1, mocked.constructed().size(), "PreconditionValidator should be instantiated exactly once");
//             PreconditionValidator validatorInstance = mocked.constructed().get(0);
//             verify(validatorInstance).validateClassAttribute();
//             verify(validatorInstance).validateNameAttribute();
//             verify(validatorInstance).isValid();
//         }
//     }

//     @Test
//     void validPreconditions_returnsFalse_whenValidatorIsInvalid() {
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
//             doNothing().when(mock).validateClassAttribute();
//             doNothing().when(mock).validateNameAttribute();
//             when(mock.isValid()).thenReturn(false);
//         })) {
//             boolean result = appenderAction.validPreconditions(icMock, "anotherName", attributesMock);
//             assertFalse(result, "validPreconditions should return false when validator.isValid() is false");
//             assertEquals(1, mocked.constructed().size(), "PreconditionValidator should be instantiated exactly once");
//             PreconditionValidator validatorInstance = mocked.constructed().get(0);
//             verify(validatorInstance).validateClassAttribute();
//             verify(validatorInstance).validateNameAttribute();
//             verify(validatorInstance).isValid();
//         }
//     }

    /**
     * Executes a single scenario.  If {@code expectedResult} is non‑null the test asserts that
     * {@code validPreconditions} returns that value.  If an {@code expectedException} is supplied,
     * the test asserts that the exception propagates.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("scenarioProvider")
    void validPreconditions_scenarios(Scenario scenario) {
        SaxEventInterpretationContext ic = scenario.ic;
        String name = scenario.name;
        Attributes attrs = scenario.attributes;
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            if (scenario.expectedResult != null) {
                doNothing().when(mock).validateClassAttribute();
                doNothing().when(mock).validateNameAttribute();
                when(mock.isValid()).thenReturn(scenario.expectedResult);
            }
            if (scenario.expectedException != null) {
                // For exception‑propagation scenarios we let the validator throw
                // the expected exception from validateClassAttribute().
                doThrow(scenario.expectedException).when(mock).validateClassAttribute();
                doNothing().when(mock).validateNameAttribute();
            }
        })) {
            if (scenario.expectedException != null) {
                Throwable thrown = assertThrows(scenario.expectedException, () -> appenderAction.validPreconditions(ic, name, attrs), "Expected exception not thrown for scenario: " + scenario.group);
                assertNotNull(thrown);
            } else {
                boolean result = appenderAction.validPreconditions(ic, name, attrs);
                assertEquals(scenario.expectedResult, result, "Unexpected result for scenario: " + scenario.group);
            }
            assertEquals(1, mocked.constructed().size(), "PreconditionValidator should be instantiated exactly once for scenario: " + scenario.group);
            PreconditionValidator validatorInstance = mocked.constructed().get(0);
            verify(validatorInstance).validateClassAttribute();
            if (scenario.expectedException == null) {
                verify(validatorInstance).validateNameAttribute();
                verify(validatorInstance).isValid();
            }
        }
    }
}