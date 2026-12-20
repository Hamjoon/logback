package ch.qos.logback.core.joran.action;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
// import ch.qos.logback.core.joran.spi.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ParamAction_validPreconditions_Test {

    // ----- collaborators ----------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    @Mock
    Attributes mockAttributes;

    // ----- objects under test -----------------------------------------------
    SaxEventInterpretationContext intercon;

    ParamAction paramAction;

    /**
     * URL used in the deprecation warning
     */
    public static final String CODES_URL = "http://logback.qos.ch/codes.html";

    /* --------------------------------------------------------------
     *  Parameterized tests for the various attribute‑missing / empty cases.
     *  All of them lead to a validator that returns false.
     * -------------------------------------------------------------- */
    private static class AttrScenario {

        final String description;

        // value returned by attributes.getValue("name")
        final String nameAttr;

        // value returned by attributes.getValue("value")
        final String valueAttr;

        AttrScenario(String description, String nameAttr, String valueAttr) {
            this.description = description;
            this.nameAttr = nameAttr;
            this.valueAttr = valueAttr;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a real (but lightweight) interpretation context – its internals are not used
        intercon = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // Create a spy of ParamAction so we can verify the protected addWarn calls
        paramAction = spy(new ParamAction());
    }

    /* --------------------------------------------------------------
     *  Helper methods for building expected warning strings
     * -------------------------------------------------------------- */
    private String expectedDeprecationWarning() {
        return "<param> element is deprecated in favor of a more direct syntax." + paramAction.atLine(intercon);
    }

    private String expectedDetailWarning() {
        return ("For details see " + CoreConstants.CODES_URL) + "#param";
    }

    private static Stream<AttrScenario> missingOrEmptyScenarios() {
        return Stream.of(
                new AttrScenario("Both attributes present and valid", "myParam", "123"),
                new AttrScenario("Missing name attribute", null, "xyz"),
                new AttrScenario("Missing value attribute", "myParam", null),
                new AttrScenario("Both attributes missing", null, null),
                new AttrScenario("Empty name attribute", "", "val"),
                new AttrScenario("Empty value attribute", "myParam", "")
        );
    }

    @Test
    void validPreconditions_returnsTrueAndAddsWarnings_whenValidatorIsValid() {
        // GIVEN – a PreconditionValidator that reports a valid state
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(
                PreconditionValidator.class,
                (mock, context) -> {
                    doNothing().when(mock).validateNameAttribute();
                    doNothing().when(mock).validateValueAttribute();
                    when(mock.isValid()).thenReturn(true);
                })) {

            // WHEN
            boolean result = paramAction.validPreconditions(intercon, "someName", mockAttributes);

            // THEN
            assertTrue(result, "validPreconditions should return true when the validator is valid");

            PreconditionValidator createdValidator = mocked.constructed().get(0);
            verify(createdValidator).validateNameAttribute();
            verify(createdValidator).validateValueAttribute();
            verify(createdValidator).isValid();

            verify(paramAction, times(1)).addWarn(expectedDeprecationWarning());
            verify(paramAction, times(1)).addWarn(expectedDetailWarning());
        }
    }

    @Test
    void validPreconditions_returnsFalseAndAddsWarnings_whenValidatorIsInvalid() {
        // GIVEN – a PreconditionValidator that reports an invalid state
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(
                PreconditionValidator.class,
                (mock, context) -> {
                    doNothing().when(mock).validateNameAttribute();
                    doNothing().when(mock).validateValueAttribute();
                    when(mock.isValid()).thenReturn(false);
                })) {

            // WHEN
            boolean result = paramAction.validPreconditions(intercon, "anotherName", mockAttributes);

            // THEN
            assertFalse(result, "validPreconditions should return false when the validator is invalid");

            PreconditionValidator createdValidator = mocked.constructed().get(0);
            verify(createdValidator).validateNameAttribute();
            verify(createdValidator).validateValueAttribute();
            verify(createdValidator).isValid();

            verify(paramAction, times(1)).addWarn(expectedDeprecationWarning());
            verify(paramAction, times(1)).addWarn(expectedDetailWarning());
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("missingOrEmptyScenarios")
    void validPreconditions_behaviourBasedOnAttributePresence(AttrScenario scenario) {
        // Arrange – mock Attributes to return the scenario‑specific values.
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("name")).thenReturn(scenario.nameAttr);
        when(attrs.getValue("value")).thenReturn(scenario.valueAttr);

        // The validator will simply return true only when both attributes are non‑null and non‑empty.
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(
                PreconditionValidator.class,
                (mock, ctx) -> {
                    boolean nameOk = scenario.nameAttr != null && !scenario.nameAttr.isEmpty();
                    boolean valueOk = scenario.valueAttr != null && !scenario.valueAttr.isEmpty();
                    doNothing().when(mock).validateNameAttribute();
                    doNothing().when(mock).validateValueAttribute();
                    when(mock.isValid()).thenReturn(nameOk && valueOk);
                })) {

            boolean result = paramAction.validPreconditions(intercon, "param", attrs);

            boolean expected = scenario.nameAttr != null && !scenario.nameAttr.isEmpty()
                    && scenario.valueAttr != null && !scenario.valueAttr.isEmpty();

            assertEquals(expected, result,
                    () -> "Unexpected result for scenario: " + scenario.description);

            verify(paramAction, times(1)).addWarn(expectedDeprecationWarning());
            verify(paramAction, times(1)).addWarn(expectedDetailWarning());
        }
    }

    /* --------------------------------------------------------------
     *  Exceptional situations – the validator (or its constructor) throws.
     * -------------------------------------------------------------- */
    @Test
    void validPreconditions_throwsNullPointerException_whenInterconIsNull() {
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(
                PreconditionValidator.class,
                (mock, ctx) -> {
                    doThrow(new NullPointerException("intercon is null"))
                            .when(mock).validateNameAttribute();
                })) {

            NullPointerException npe = assertThrows(NullPointerException.class,
                    () -> paramAction.validPreconditions(null, "param", mockAttributes));

            assertTrue(npe.getMessage().contains("intercon"),
                    "Exception message should mention 'intercon'");

            verify(paramAction, never()).addWarn(anyString());
        }
    }

    @Test
    void validPreconditions_throwsNullPointerException_whenAttributesIsNull() {
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(
                PreconditionValidator.class,
                (mock, ctx) -> {
                    doThrow(new NullPointerException("attributes is null"))
                            .when(mock).validateNameAttribute();
                })) {

            NullPointerException npe = assertThrows(NullPointerException.class,
                    () -> paramAction.validPreconditions(intercon, "param", null));

            assertTrue(npe.getMessage().contains("attributes"),
                    "Exception message should mention 'attributes'");

            verify(paramAction, never()).addWarn(anyString());
        }
    }

    @Test
    void validPreconditions_throwsNullPointerException_whenNameArgumentIsNull() {
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(
                PreconditionValidator.class,
                (mock, ctx) -> {
                    doThrow(new NullPointerException("name argument is null"))
                            .when(mock).validateNameAttribute();
                })) {

            NullPointerException npe = assertThrows(NullPointerException.class,
                    () -> paramAction.validPreconditions(intercon, null, mockAttributes));

            assertTrue(npe.getMessage().contains("name"),
                    "Exception message should mention 'name'");

            verify(paramAction, never()).addWarn(anyString());
        }
    }

    @Test
    void validPreconditions_propagatesIllegalArgumentException_fromAttributes() {
        // Simulate Attributes#getValue throwing an IllegalArgumentException.
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(
                PreconditionValidator.class,
                (mock, ctx) -> {
                    doThrow(new IllegalArgumentException("bad attribute"))
                            .when(mock).validateNameAttribute();
                })) {

            IllegalArgumentException iae = assertThrows(IllegalArgumentException.class,
                    () -> paramAction.validPreconditions(intercon, "param", mockAttributes));

            assertTrue(iae.getMessage().contains("bad attribute"),
                    "Exception message should contain 'bad attribute'");

            verify(paramAction, never()).addWarn(anyString());
        }
    }
}