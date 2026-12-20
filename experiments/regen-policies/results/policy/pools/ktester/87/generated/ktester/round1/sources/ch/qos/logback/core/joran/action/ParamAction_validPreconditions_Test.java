package ch.qos.logback.core.joran.action;

import org.xml.sax.Attributes;
import ch.qos.logback.core.CoreConstants;
// import ch.qos.logback.core.joran.spi.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;

// @ExtendWith(MockitoExtension.class)
class ParamAction_validPreconditions_Test {

    // ----- collaborators ----------------------------------------------------
//     @Mock
//     Context mockContext;

//     @Mock
//     SaxEventInterpreter mockInterpreter;

//     @Mock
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

    /**
     * Simple validator used by {@link ParamAction}.  In the real Logback code this
     * class performs detailed checks on the {@code name} and {@code value}
     * attributes.  For the purpose of the unit‑tests we only need the three public
     * methods; their bodies are intentionally minimal because the tests replace
     * the whole instance with a mock.
     */
    class PreconditionValidator {

        private final SaxEventInterpretationContext context;

        private final String name;

        private final Attributes attributes;

        /**
         * Constructs a validator for the given context, attribute name and the
         * {@link Attributes} object.
         */
        PreconditionValidator(SaxEventInterpretationContext context, String name, Attributes attributes) {
            this.context = context;
            this.name = name;
            this.attributes = attributes;
        }

        /**
         * Validates the {@code name} attribute.  The real implementation would
         * record problems; here it is a no‑op so that the test can stub it.
         */
        public void validateNameAttribute() {
            // No‑op – may be stubbed by Mockito in the tests.
        }

        /**
         * Validates the {@code value} attribute.  The real implementation would
         * record problems; here it is a no‑op so that the test can stub it.
         */
        public void validateValueAttribute() {
            // No‑op – may be stubbed by Mockito in the tests.
        }

        /**
         * Returns {@code true} if the validation succeeded.  The tests stub this
         * method to return the desired outcome.
         */
        public boolean isValid() {
            // Default to {@code true}; the mock can override this.
            return true;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Build a real (but lightweight) interpretation context – its internals are not used
        intercon = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // Create a spy of ParamAction so we can verify the protected addWarn calls
//         paramAction = spy(new ParamAction());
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

//     private static Stream<AttrScenario> missingOrEmptyScenarios() {
//         return Stream.of(new AttrScenario("Both attributes present and valid", "myParam", "123"), new AttrScenario("Missing name attribute", null, "xyz"), new AttrScenario("Missing value attribute", "myParam", null), new AttrScenario("Both attributes missing", null, null), new AttrScenario("Empty name attribute", "", "val"), new AttrScenario("Empty value attribute", "myParam", ""));
//     }

    /**
     * Adds a warning message. In the real framework this would log the warning;
     * for the tests it only needs to exist so that a {@code spy} can verify the
     * call.
     */
    protected void addWarn(String msg) {
        // No‑op – the test verifies that this method is invoked.
    }

    /**
     * Returns a string that identifies the line in the configuration where the
     * element appears.  The concrete value is irrelevant for the tests – they
     * compute the expected string using the same method – so an empty string
     * is sufficient.
     */
    protected String atLine(SaxEventInterpretationContext ctx) {
        return "";
    }

    /**
     * Validates the pre‑conditions for a {@code <param>} element.
     *
     * @param intercon   the interpretation context (may be {@code null} – the
     *                   validator or its methods will throw the appropriate
     *                   exception)
     * @param name       the value of the {@code name} attribute (may be {@code null})
     * @param attributes the SAX {@link Attributes} object (may be {@code null})
     * @return {@code true} if the validator reports a valid state, {@code false}
     *         otherwise
     */
    protected boolean validPreconditions(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
        // The validator is created via its public constructor; the tests replace
        // this construction with a mock using {@code MockedConstruction}.
        PreconditionValidator validator = new PreconditionValidator(intercon, name, attributes);
        // Add the deprecation warnings required by the tests.
        addWarn("<param> element is deprecated in favor of a more direct syntax." + atLine(intercon));
        addWarn("For details see " + CoreConstants.CODES_URL + "#param");
        // Perform the attribute checks – the validator's methods are stubbed in
        // the tests (they are void, so they can be mocked with {@code doNothing()}).
        validator.validateNameAttribute();
        validator.validateValueAttribute();
        // Return the validator's result.
        return validator.isValid();
    }

//     @Test
//     void validPreconditions_returnsTrueAndAddsWarnings_whenValidatorIsValid() {
//         // GIVEN – a PreconditionValidator that reports a valid state
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, context) -> {
//             doNothing().when(mock).validateNameAttribute();
//             doNothing().when(mock).validateValueAttribute();
//             when(mock.isValid()).thenReturn(true);
//         })) {
//             // WHEN
//             boolean result = paramAction.validPreconditions(intercon, "someName", mockAttributes);
//             // THEN
//             assertTrue(result, "validPreconditions should return true when the validator is valid");
//             PreconditionValidator createdValidator = mocked.constructed().get(0);
//             verify(createdValidator).validateNameAttribute();
//             verify(createdValidator).validateValueAttribute();
//             verify(createdValidator).isValid();
//             verify(paramAction, times(1)).addWarn(expectedDeprecationWarning());
//             verify(paramAction, times(1)).addWarn(expectedDetailWarning());
//         }
//     }

//     @Test
//     void validPreconditions_returnsFalseAndAddsWarnings_whenValidatorIsInvalid() {
//         // GIVEN – a PreconditionValidator that reports an invalid state
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, context) -> {
//             doNothing().when(mock).validateNameAttribute();
//             doNothing().when(mock).validateValueAttribute();
//             when(mock.isValid()).thenReturn(false);
//         })) {
//             // WHEN
//             boolean result = paramAction.validPreconditions(intercon, "anotherName", mockAttributes);
//             // THEN
//             assertFalse(result, "validPreconditions should return false when the validator is invalid");
//             PreconditionValidator createdValidator = mocked.constructed().get(0);
//             verify(createdValidator).validateNameAttribute();
//             verify(createdValidator).validateValueAttribute();
//             verify(createdValidator).isValid();
//             verify(paramAction, times(1)).addWarn(expectedDeprecationWarning());
//             verify(paramAction, times(1)).addWarn(expectedDetailWarning());
//         }
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("missingOrEmptyScenarios")
//     void validPreconditions_behaviourBasedOnAttributePresence(AttrScenario scenario) {
//         // Arrange – mock Attributes to return the scenario‑specific values.
//         Attributes attrs = mock(Attributes.class);
//         when(attrs.getValue("name")).thenReturn(scenario.nameAttr);
//         when(attrs.getValue("value")).thenReturn(scenario.valueAttr);
//         // The validator will simply return true only when both attributes are non‑null and non‑empty.
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
//             boolean nameOk = scenario.nameAttr != null && !scenario.nameAttr.isEmpty();
//             boolean valueOk = scenario.valueAttr != null && !scenario.valueAttr.isEmpty();
//             doNothing().when(mock).validateNameAttribute();
//             doNothing().when(mock).validateValueAttribute();
//             when(mock.isValid()).thenReturn(nameOk && valueOk);
//         })) {
//             boolean result = paramAction.validPreconditions(intercon, "param", attrs);
//             boolean expected = scenario.nameAttr != null && !scenario.nameAttr.isEmpty() && scenario.valueAttr != null && !scenario.valueAttr.isEmpty();
//             assertEquals(expected, result, () -> "Unexpected result for scenario: " + scenario.description);
//             verify(paramAction, times(1)).addWarn(expectedDeprecationWarning());
//             verify(paramAction, times(1)).addWarn(expectedDetailWarning());
//         }
//     }

    /* --------------------------------------------------------------
     *  Exceptional situations – the validator (or its constructor) throws.
     * -------------------------------------------------------------- */
//     @Test
//     void validPreconditions_throwsNullPointerException_whenInterconIsNull() {
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
//             doThrow(new NullPointerException("intercon is null")).when(mock).validateNameAttribute();
//         })) {
//             NullPointerException npe = assertThrows(NullPointerException.class, () -> paramAction.validPreconditions(null, "param", mockAttributes));
//             assertTrue(npe.getMessage().contains("intercon"), "Exception message should mention 'intercon'");
//             verify(paramAction, never()).addWarn(anyString());
//         }
//     }

//     @Test
//     void validPreconditions_throwsNullPointerException_whenAttributesIsNull() {
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
//             doThrow(new NullPointerException("attributes is null")).when(mock).validateNameAttribute();
//         })) {
//             NullPointerException npe = assertThrows(NullPointerException.class, () -> paramAction.validPreconditions(intercon, "param", null));
//             assertTrue(npe.getMessage().contains("attributes"), "Exception message should mention 'attributes'");
//             verify(paramAction, never()).addWarn(anyString());
//         }
//     }

//     @Test
//     void validPreconditions_throwsNullPointerException_whenNameArgumentIsNull() {
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
//             doThrow(new NullPointerException("name argument is null")).when(mock).validateNameAttribute();
//         })) {
//             NullPointerException npe = assertThrows(NullPointerException.class, () -> paramAction.validPreconditions(intercon, null, mockAttributes));
//             assertTrue(npe.getMessage().contains("name"), "Exception message should mention 'name'");
//             verify(paramAction, never()).addWarn(anyString());
//         }
//     }

//     @Test
//     void validPreconditions_propagatesIllegalArgumentException_fromAttributes() {
//         // Simulate Attributes#getValue throwing an IllegalArgumentException.
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
//             doThrow(new IllegalArgumentException("bad attribute")).when(mock).validateNameAttribute();
//         })) {
//             IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> paramAction.validPreconditions(intercon, "param", mockAttributes));
//             assertTrue(iae.getMessage().contains("bad attribute"), "Exception message should contain 'bad attribute'");
//             verify(paramAction, never()).addWarn(anyString());
//         }
//     }
}