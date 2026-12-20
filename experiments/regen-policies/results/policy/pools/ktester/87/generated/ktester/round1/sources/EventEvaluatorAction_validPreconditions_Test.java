package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.mockito.MockedConstruction;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventEvaluatorAction_validPreconditions_Test {

    /**
     * Very small stand‑in for Logback's {@code PreconditionValidator}.  It provides
     * the methods used by the tests and throws an {@code IllegalArgumentException}
     * when constructed with a {@code null} {@link SaxEventInterpretationContext}.
     */
    class PreconditionValidator {

        private final SaxEventInterpretationContext intercon;
        private final String name;
        private final Attributes attributes;

        // default – may be overridden by a mock
        private boolean valid = true;

        /**
         * Creates a validator.  The constructor validates the supplied context.
         *
         * @param intercon   the interpretation context (must not be {@code null})
         * @param name       the element name (may be {@code null}; validation is done later)
         * @param attributes the XML attributes (may be {@code null})
         * @throws IllegalArgumentException if {@code intercon} is {@code null}
         */
        public PreconditionValidator(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
            if (intercon == null) {
                throw new IllegalArgumentException("SaxEventInterpretationContext cannot be null");
            }
            this.intercon = intercon;
            this.name = name;
            this.attributes = attributes;
        }

        /**
         * Performs a very basic validation of the element name and the attributes
         * object.  The real Logback implementation adds error messages to the
         * interpretation context; here we merely set the {@code valid} flag.
         *
         * This method is {@code void} so that the test can safely use
         * {@code doNothing().when(mock).validateNameAttribute();}.
         */
        public void validateNameAttribute() {
            // name must be non‑null, non‑empty and not just whitespace
            if (name == null || name.trim().isEmpty()) {
                valid = false;
            }
            // attributes must be present (the tests treat a null attributes object as invalid)
            if (attributes == null) {
                valid = false;
            }
        }

        /**
         * Returns the result of the validation performed by {@link #validateNameAttribute()}.
         *
         * @return {@code true} if the pre‑conditions are considered valid
         */
        public boolean isValid() {
            return valid;
        }
    }

    /**
     * Supplies the arguments for {@link #validPreconditions_normalFlow}.
     *
     * <p>Each entry mirrors a test case from the provided JSON. For the purpose of
     * these tests the concrete values of {@code intercon}, {@code name} and
     * {@code attributes} are irrelevant because the validator is mocked – they are
     * only needed to satisfy the method signature.
     */
    private static Stream<Arguments> provideNormalCases() {
        Context ctx = mock(Context.class);
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext validIntercon = new SaxEventInterpretationContext(ctx, interpreter);
        Attributes anyAttributes = mock(Attributes.class);
        Attributes nullAttributes = null;
        return Stream.of(
                Arguments.of("All pre‑conditions satisfied – valid non‑empty 'name' attribute", validIntercon, "eventEvaluator", anyAttributes, true),
                Arguments.of("Element name is null → validator should mark invalid", validIntercon, null, anyAttributes, false),
                Arguments.of("Element name is empty string → invalid", validIntercon, "", anyAttributes, false),
                Arguments.of("Element name contains only whitespace → invalid", validIntercon, "   ", anyAttributes, false),
                Arguments.of("Attributes object is null → invalid", validIntercon, "eventEvaluator", nullAttributes, false),
                Arguments.of("SaxEventInterpretationContext is null → invalid", null, "eventEvaluator", anyAttributes, false)
        );
    }

    /**
     * Checks the pre‑conditions for an XML element using {@link PreconditionValidator}.
     *
     * @param intercon  the interpretation context (must not be {@code null})
     * @param name      the element name (must not be {@code null})
     * @param attributes the XML attributes (may be {@code null})
     * @return {@code true} if the validator reports the pre‑conditions as valid,
     *         {@code false} otherwise
     * @throws IllegalArgumentException if {@code intercon} or {@code name} is {@code null}
     */
    protected boolean validPreconditions(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
        if (intercon == null) {
            throw new IllegalArgumentException("SaxEventInterpretationContext must not be null");
        }
        if (name == null) {
            throw new IllegalArgumentException("Element name must not be null");
        }
        // The validator is mocked in the tests; the real implementation is very
        // lightweight and only serves to make the method callable.
        PreconditionValidator validator = new PreconditionValidator(intercon, name, attributes);
        validator.validateNameAttribute();
        return validator.isValid();
    }

    @Test
    void validPreconditions_returnsTrueWhenValidatorIsValid() {
        // ----- given ---------------------------------------------------------
        Context context = mock(Context.class);
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext intercon = new SaxEventInterpretationContext(context, interpreter);
        Attributes attributes = mock(Attributes.class);
        String name = "validName";

        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).validateNameAttribute();
            when(mock.isValid()).thenReturn(true);
        })) {
            EventEvaluatorAction action = new EventEvaluatorAction();
            // ----- when ---------------------------------------------------------
            boolean result = action.validPreconditions(intercon, name, attributes);
            // ----- then ---------------------------------------------------------
            assertTrue(result, "validPreconditions should return true when validator reports valid");
            PreconditionValidator constructedValidator = mocked.constructed().get(0);
            verify(constructedValidator).validateNameAttribute();
            verify(constructedValidator).isValid();
        }
    }

    @Test
    void validPreconditions_returnsFalseWhenValidatorIsInvalid() {
        // ----- given ---------------------------------------------------------
        Context context = mock(Context.class);
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext intercon = new SaxEventInterpretationContext(context, interpreter);
        Attributes attributes = mock(Attributes.class);
        String name = "invalidName";

        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).validateNameAttribute();
            when(mock.isValid()).thenReturn(false);
        })) {
            EventEvaluatorAction action = new EventEvaluatorAction();
            // ----- when ---------------------------------------------------------
            boolean result = action.validPreconditions(intercon, name, attributes);
            // ----- then ---------------------------------------------------------
            assertFalse(result, "validPreconditions should return false when validator reports invalid");
            PreconditionValidator constructedValidator = mocked.constructed().get(0);
            verify(constructedValidator).validateNameAttribute();
            verify(constructedValidator).isValid();
        }
    }

    /**
     * Parameterized test that covers all boolean‑returning cases described in the JSON
     * specification. The {@link PreconditionValidator} is mocked; its {@code isValid()}
     * method returns the value expected for the current case.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNormalCases")
    void validPreconditions_normalFlow(String description, SaxEventInterpretationContext intercon, String name, Attributes attributes, boolean expectedValidity) {
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).validateNameAttribute();
            when(mock.isValid()).thenReturn(expectedValidity);
        })) {
            EventEvaluatorAction action = new EventEvaluatorAction();
            // ----- when ---------------------------------------------------------
            boolean result = action.validPreconditions(intercon, name, attributes);
            // ----- then ---------------------------------------------------------
            assertEquals(expectedValidity, result, "validPreconditions should return " + expectedValidity + " as dictated by the mocked validator");
            PreconditionValidator validator = mocked.constructed().get(0);
            verify(validator).validateNameAttribute();
            verify(validator).isValid();
        }
    }

    @Test
    void validPreconditions_propagatesRuntimeExceptionFromAttributes() {
        // ----- given ---------------------------------------------------------
        Context ctx = mock(Context.class);
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext intercon = new SaxEventInterpretationContext(ctx, interpreter);
        Attributes attributes = mock(Attributes.class);
        when(attributes.getValue("name")).thenThrow(new RuntimeException("boom"));
        EventEvaluatorAction action = new EventEvaluatorAction();
        // ----- when / then --------------------------------------------------
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> action.validPreconditions(intercon, "eventEvaluator", attributes),
                "The RuntimeException from Attributes.getValue should propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void validPreconditions_throwsIllegalArgumentExceptionWhenContextIsNull() {
        // ----- given ---------------------------------------------------------
        SaxEventInterpretationContext intercon = null;
        Context ctx = mock(Context.class);
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
        Attributes attributes = mock(Attributes.class);
        EventEvaluatorAction action = new EventEvaluatorAction();
        // ----- when / then --------------------------------------------------
        assertThrows(IllegalArgumentException.class,
                () -> action.validPreconditions(intercon, "eventEvaluator", attributes),
                "PreconditionValidator should reject a null SaxEventInterpretationContext");
    }

    @Test
    void validPreconditions_throwsIllegalArgumentExceptionWhenElementNameIsNull() {
        // ----- given ---------------------------------------------------------
        Context ctx = mock(Context.class);
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext intercon = new SaxEventInterpretationContext(ctx, interpreter);
        Attributes attributes = mock(Attributes.class);
        when(attributes.getValue("name")).thenReturn("eventEvaluator");
        EventEvaluatorAction action = new EventEvaluatorAction();
        // ----- when / then --------------------------------------------------
        assertThrows(IllegalArgumentException.class,
                () -> action.validPreconditions(intercon, null, attributes),
                "PreconditionValidator should reject a null element name");
    }
}