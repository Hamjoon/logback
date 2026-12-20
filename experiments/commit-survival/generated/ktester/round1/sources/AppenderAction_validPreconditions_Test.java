package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;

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

    @BeforeEach
    void setupBeforeEach() {
        appenderAction = new AppenderAction();
        // Default mocks – individual scenarios may replace them with null.
        icMock = mock(SaxEventInterpretationContext.class);
        attributesMock = mock(Attributes.class);
    }

    /**
     * Supplies all test scenarios described in the JSON specification.
     */
    private static Stream<Scenario> scenarioProvider() {
        // Helper lambdas to create attribute mocks with specific getValue behaviour.
        // The behaviour is not used by the mocked validator, but we keep it for completeness.
        java.util.function.Function<String, Attributes> attrsWith = (String description) -> {
            Attributes attrs = mock(Attributes.class);
            // Very simple parsing of the description string to set up getValue().
            // Example description: "class=\"ch.qos.logback.core.ConsoleAppender\", name=\"STDOUT\""
            if (description != null) {
                for (String part : description.split(",")) {
                    String[] kv = part.trim().split("=", 2);
                    if (kv.length == 2) {
                        String key = kv[0];
                        String rawVal = kv[1];
                        // strip surrounding quotes if present
                        String val = rawVal.replaceAll("^\"|\"$", "");
                        when(attrs.getValue(key)).thenReturn(val);
                    }
                }
            }
            return attrs;
        };
        return List.of(// -----------------------------------------------------------------
        // Positive cases – validator returns true
        // -----------------------------------------------------------------
        new Scenario("validPreconditions - all attributes present", mock(SaxEventInterpretationContext.class), "appender", attrsWith.apply("class=\"ch.qos.logback.core.ConsoleAppender\", name=\"STDOUT\""), true, null), new Scenario("validPreconditions - extra irrelevant attributes present", mock(SaxEventInterpretationContext.class), "appender", attrsWith.apply("class=\"ch.qos.logback.core.ConsoleAppender\", name=\"STDOUT\", target=\"System.out\""), true, null), // -----------------------------------------------------------------
        // Negative boolean cases – validator returns false
        // -----------------------------------------------------------------
        new Scenario("validPreconditions - missing class attribute", mock(SaxEventInterpretationContext.class), "appender", attrsWith.apply("name=\"STDOUT\""), false, null), new Scenario("validPreconditions - missing name attribute", mock(SaxEventInterpretationContext.class), "appender", attrsWith.apply("class=\"ch.qos.logback.core.ConsoleAppender\""), false, null), new Scenario("validPreconditions - both required attributes missing", mock(SaxEventInterpretationContext.class), "appender", attrsWith.apply(""), false, null), new Scenario("validPreconditions - empty class attribute value", mock(SaxEventInterpretationContext.class), "appender", attrsWith.apply("class=\"\", name=\"STDOUT\""), false, null), new Scenario("validPreconditions - empty name attribute value", mock(SaxEventInterpretationContext.class), "appender", attrsWith.apply("class=\"ch.qos.logback.core.ConsoleAppender\", name=\"\""), false, null), new Scenario("validPreconditions - whitespace-only attribute values", mock(SaxEventInterpretationContext.class), "appender", attrsWith.apply("class=\"   \", name=\"   \""), false, null), new Scenario("validPreconditions - null Attributes object", mock(SaxEventInterpretationContext.class), "appender", null, false, null), new Scenario("validPreconditions - null SaxEventInterpretationContext", null, "appender", attrsWith.apply("class=\"ch.qos.logback.core.ConsoleAppender\", name=\"STDOUT\""), false, null), new Scenario("validPreconditions - null element name", mock(SaxEventInterpretationContext.class), null, attrsWith.apply("class=\"ch.qos.logback.core.ConsoleAppender\", name=\"STDOUT\""), false, null), // -----------------------------------------------------------------
        // Exception‑propagation cases
        // -----------------------------------------------------------------
        new Scenario("validPreconditions - NullPointerException when ic is null", null, "appender", attrsWith.apply("class=\"ch.qos.logback.core.ConsoleAppender\", name=\"STDOUT\""), null, NullPointerException.class), new Scenario("validPreconditions - NullPointerException when element name is null", mock(SaxEventInterpretationContext.class), null, attrsWith.apply("class=\"ch.qos.logback.core.ConsoleAppender\", name=\"STDOUT\""), null, NullPointerException.class), new Scenario("validPreconditions - NullPointerException when Attributes is null", mock(SaxEventInterpretationContext.class), "appender", null, null, NullPointerException.class), new Scenario("validPreconditions - IllegalArgumentException for malformed class attribute", mock(SaxEventInterpretationContext.class), "appender", attrsWith.apply("class=\"com.example..BadClass\", name=\"STDOUT\""), null, IllegalArgumentException.class), new Scenario("validPreconditions - ClassNotFoundException for non‑existent class", mock(SaxEventInterpretationContext.class), "appender", attrsWith.apply("class=\"com.nonexistent.FakeAppender\", name=\"STDOUT\""), null, ClassNotFoundException.class), new Scenario("validPreconditions - RuntimeException from Attributes implementation", mock(SaxEventInterpretationContext.class), "appender", createThrowingAttributes(), null, RuntimeException.class)).stream();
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

    @Test
    void validPreconditions_returnsTrue_whenValidatorIsValid() {
        // GIVEN – a PreconditionValidator that reports a valid state
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // The constructor arguments are not needed for the behaviour we verify,
            // but we can assert they are what we expect if desired.
            doNothing().when(mock).validateClassAttribute();
            doNothing().when(mock).validateNameAttribute();
            when(mock.isValid()).thenReturn(true);
        })) {
            // WHEN
            boolean result = appenderAction.validPreconditions(icMock, "someName", attributesMock);
            // THEN
            assertTrue(result, "validPreconditions should return true when validator.isValid() is true");
            // Verify that the validator was constructed exactly once with the expected arguments.
            assertEquals(1, mocked.constructed().size(), "PreconditionValidator should be instantiated exactly once");
            PreconditionValidator validatorInstance = mocked.constructed().get(0);
            verify(validatorInstance).validateClassAttribute();
            verify(validatorInstance).validateNameAttribute();
            verify(validatorInstance).isValid();
        }
    }

    @Test
    void validPreconditions_returnsFalse_whenValidatorIsInvalid() {
        // GIVEN – a PreconditionValidator that reports an invalid state
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).validateClassAttribute();
            doNothing().when(mock).validateNameAttribute();
            when(mock.isValid()).thenReturn(false);
        })) {
            // WHEN
            boolean result = appenderAction.validPreconditions(icMock, "anotherName", attributesMock);
            // THEN
            assertFalse(result, "validPreconditions should return false when validator.isValid() is false");
            // Verify interaction as in the positive case.
            assertEquals(1, mocked.constructed().size(), "PreconditionValidator should be instantiated exactly once");
            PreconditionValidator validatorInstance = mocked.constructed().get(0);
            verify(validatorInstance).validateClassAttribute();
            verify(validatorInstance).validateNameAttribute();
            verify(validatorInstance).isValid();
        }
    }

    /**
     * Executes a single scenario.  If {@code expectedResult} is non‑null the test asserts that
     * {@code validPreconditions} returns that value.  If an {@code expectedException} is supplied,
     * the test asserts that the exception propagates.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("scenarioProvider")
    void validPreconditions_scenarios(Scenario scenario) {
        // -----------------------------------------------------------------
        // Arrange – prepare the arguments according to the scenario.
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ic = scenario.ic != null ? scenario.ic : null;
        String name = scenario.name != null ? scenario.name : null;
        Attributes attrs = scenario.attributes != null ? scenario.attributes : null;
        // -----------------------------------------------------------------
        // Mock PreconditionValidator construction.
        // -----------------------------------------------------------------
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // For boolean‑returning scenarios we stub the validator methods.
            if (scenario.expectedResult != null) {
                doNothing().when(mock).validateClassAttribute();
                doNothing().when(mock).validateNameAttribute();
                when(mock.isValid()).thenReturn(scenario.expectedResult);
            }
            // For exception‑throwing scenarios we make one of the validation
            // methods throw the expected exception.
            if (scenario.expectedException != null) {
                // The validator first calls validateClassAttribute() then
                // validateNameAttribute().  We throw from the first method.
                doThrow(scenario.expectedException).when(mock).validateClassAttribute();
                // The second method is not expected to be reached, but we
                // provide a harmless stub just in case.
                doNothing().when(mock).validateNameAttribute();
            }
        })) {
            // -----------------------------------------------------------------
            // Act & Assert
            // -----------------------------------------------------------------
            if (scenario.expectedException != null) {
                // The validator is expected to throw the configured exception,
                // which should propagate out of validPreconditions().
                Throwable thrown = assertThrows(scenario.expectedException, () -> appenderAction.validPreconditions(ic, name, attrs), "Expected exception not thrown for scenario: " + scenario.group);
                assertNotNull(thrown);
            } else {
                boolean result = appenderAction.validPreconditions(ic, name, attrs);
                assertEquals(scenario.expectedResult, result, "Unexpected result for scenario: " + scenario.group);
            }
            // Verify that exactly one validator instance was created.
            assertEquals(1, mocked.constructed().size(), "PreconditionValidator should be instantiated exactly once for scenario: " + scenario.group);
            PreconditionValidator validatorInstance = mocked.constructed().get(0);
            // Verify the expected interactions based on the scenario type.
            if (scenario.expectedException != null) {
                verify(validatorInstance).validateClassAttribute();
                // validateNameAttribute may or may not be called depending on where the exception occurs.
            } else {
                verify(validatorInstance).validateClassAttribute();
                verify(validatorInstance).validateNameAttribute();
                verify(validatorInstance).isValid();
            }
        }
    }
}
