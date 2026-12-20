package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;

// @ExtendWith(MockitoExtension.class)
class AppenderRefAction_validPreconditions_Test {

    private final SaxEventInterpretationContext context;

    private final String elementName;

    private final Attributes attributes;

    private boolean valid = true;

    /**
     * Helper that checks the pre‑conditions required for an {@code <appender-ref>}
     * element.
     *
     * <p>The real Logback class contains many more checks; for the purpose of the
     * tests we only need a subset that validates the {@code ref} attribute and
     * ensures that the constructor rejects {@code null} arguments.</p>
     */
    class PreconditionValidator {

        private final SaxEventInterpretationContext context;

        private final String elementName;

        private final Attributes attributes;

        private boolean valid = true;

        /**
         * Creates a new validator.
         *
         * @throws IllegalArgumentException if any argument is {@code null}
         */
        PreconditionValidator(SaxEventInterpretationContext context, String elementName, Attributes attributes) {
            if (context == null) {
                throw new IllegalArgumentException("SaxEventInterpretationContext must not be null");
            }
            if (elementName == null) {
                throw new IllegalArgumentException("Element name must not be null");
            }
            if (attributes == null) {
                throw new IllegalArgumentException("Attributes must not be null");
            }
            this.context = context;
            this.elementName = elementName;
            this.attributes = attributes;
        }

        /**
         * Validates the {@code ref} attribute according to the rules exercised by the
         * unit‑tests:
         * <ul>
         *   <li>The element name must be exactly {@code "appender-ref"} (case‑sensitive).</li>
         *   <li>The {@code ref} attribute must be present, non‑empty after trimming,
         *       and must not contain a comma (i.e. only a single appender name is allowed).</li>
         * </ul>
         * If any rule is violated {@code valid} is set to {@code false}.
         *
         * This method is declared {@code void} so that the test suite can safely
         * mock it with {@code doNothing()}.
         */
        void validateRefAttribute() {
            // element name must be exactly "appender-ref"
            if (!"appender-ref".equals(elementName)) {
                valid = false;
                return;
            }
            String ref = attributes.getValue("ref");
            if (ref == null) {
                valid = false;
                return;
            }
            ref = ref.trim();
            // empty after trimming or contains a comma → invalid
            if (ref.isEmpty() || ref.contains(",")) {
                valid = false;
            }
        }

        /**
         * Returns the result of the validation performed by {@link #validateRefAttribute()}.
         */
        boolean isValid() {
            return valid;
        }
    }

    /**
     * Returns a mock {@link SaxEventInterpretationContext}.
     */
//     private static SaxEventInterpretationContext mockInterconValid() {
//         return mock(SaxEventInterpretationContext.class);
//     }

    /**
     * Creates a mock {@link Attributes} according to the supplied description.
     *
     * @param scenario one of:
     *                 <ul>
     *                 <li>"null" – the method receives a {@code null} reference.</li>
     *                 <li>"noRef" – the {@code Attributes} object exists but does not contain a {@code ref}
     *                 attribute (i.e. {@code getValue("ref")} returns {@code null}).</li>
     *                 <li>any other string – the string is used as the value returned for {@code getValue("ref")}.</li>
     *                 </ul>
     */
//     private static Attributes attributesForScenario(String scenario) {
//         if ("null".equals(scenario)) {
//             return null;
//         }
//         Attributes attrs = mock(Attributes.class);
//         if ("noRef".equals(scenario)) {
//             when(attrs.getValue("ref")).thenReturn(null);
//         } else {
//             when(attrs.getValue("ref")).thenReturn(scenario);
//         }
//         return attrs;
//     }

    /**
     * Valid “ref” attribute cases – the validator must report {@code true}.
     */
//     private static Stream<Arguments> validRefAttributeScenarios() {
//         return Stream.of(Arguments.of("valid", "appender-ref", "myAppender", true, "Attributes contain a non‑empty 'ref' attribute; validator should accept the precondition and return true."), Arguments.of("valid", "appender-ref", "   myAppender   ", true, "Attributes contain a 'ref' attribute with surrounding whitespace; validator should trim and treat it as valid, returning true."));
//     }

    /**
     * Invalid “ref” attribute cases – the validator must report {@code false}.
     */
//     private static Stream<Arguments> invalidRefAttributeScenarios() {
//         return Stream.of(Arguments.of("valid", "appender-ref", "noRef", false, "Attributes do not contain a 'ref' attribute; validator should mark the precondition as invalid."), Arguments.of("valid", "appender-ref", "", false, "The 'ref' attribute is present but empty; validator should treat it as invalid."), Arguments.of("valid", "appender-ref", "   ", false, "The 'ref' attribute contains only whitespace; after trimming it becomes empty, so the precondition should be invalid."), Arguments.of("valid", "appender-ref", "myAppender,anotherAppender", false, "The 'ref' attribute contains multiple comma‑separated values; the validator expects a single appender name and should reject this."));
//     }

    /**
     * Scenarios where one of the method arguments is {@code null}.
     */
//     private static Stream<Arguments> nullOrMissingParameterScenarios() {
//         return Stream.of(Arguments.of("null", "appender-ref", "myAppender", false, "The interpretation context is null; the validator cannot perform checks and should return false."), Arguments.of("valid", null, "myAppender", false, "The element name is null; the validator should treat this as an invalid precondition."), Arguments.of("valid", "appender-ref", "null", false, "The Attributes object is null; the validator cannot read the 'ref' attribute and must return false."));
//     }

    /**
     * Element name is not the expected literal “appender-ref”.
     */
//     private static Stream<Arguments> incorrectElementNameScenarios() {
//         return Stream.of(Arguments.of("valid", "logger", "myAppender", false, "The element name is not 'appender-ref'; the validator should reject the precondition even though a 'ref' attribute is present."), Arguments.of("valid", "APPENDER-REF", "myAppender", false, "Element name differs in case from the expected 'appender-ref'; validation should be case‑sensitive and therefore fail."));
//     }

    /**
     * Constructor‑argument validation – the real {@link PreconditionValidator}
     * constructor is expected to throw {@link IllegalArgumentException} when
     * a required argument is {@code null}.  No mocking is applied here so the
     * real constructor behaviour is exercised.
     */
//     private static Stream<Arguments> constructorArgumentExceptionScenarios() {
//         return Stream.of(Arguments.of("null", "appender-ref", "myAppender", IllegalArgumentException.class, "The SaxEventInterpretationContext is null; PreconditionValidator constructor should reject null context and throw IllegalArgumentException."), Arguments.of("valid", null, "myAppender", IllegalArgumentException.class, "The element name is null; PreconditionValidator constructor should validate the name argument and throw IllegalArgumentException."), Arguments.of("valid", "appender-ref", "null", IllegalArgumentException.class, "The Attributes object is null; PreconditionValidator constructor should reject a null Attributes instance and throw IllegalArgumentException."));
//     }

    /**
     * Validate the pre‑conditions for an {@code <appender-ref>} element.
     *
     * @param context      the current {@link SaxEventInterpretationContext}
     * @param elementName  the name of the XML element (expected to be
     *                     {@code "appender-ref"})
     * @param attributes   the SAX {@link Attributes} of the element
     * @return {@code true} if the pre‑conditions are satisfied, {@code false}
     *         otherwise.
     */
    protected boolean validPreconditions(SaxEventInterpretationContext context, String elementName, Attributes attributes) {
        // The constructor of PreconditionValidator is responsible for argument
        // validation (it throws IllegalArgumentException for null arguments).
        PreconditionValidator validator = new PreconditionValidator(context, elementName, attributes);
        // Perform the specific validation for the "ref" attribute.
        validator.validateRefAttribute();
        // Return the result computed by the validator.
        return validator.isValid();
    }

    /**
     * Validates the {@code ref} attribute according to the rules exercised by
     * the unit‑tests:
     *
     * <ul>
     *   <li>The element name must be exactly {@code "appender‑ref"} (case‑sensitive).</li>
     *   <li>The {@code ref} attribute must be present, non‑empty after trimming,
     *       and must not contain a comma (i.e. only a single appender name is allowed).</li>
     * </ul>
     *
     * If any rule is violated {@code valid} is set to {@code false}.
     */
    public void validateRefAttribute() {
        // element name must be exactly "appender-ref"
        if (!"appender-ref".equals(elementName)) {
            valid = false;
            return;
        }
        String ref = attributes.getValue("ref");
        if (ref == null) {
            valid = false;
            return;
        }
        ref = ref.trim();
        // empty after trimming or contains a comma → invalid
        if (ref.isEmpty() || ref.contains(",")) {
            valid = false;
        }
    }

    /**
     * Returns the result of the validation performed by {@link #validateRefAttribute()}.
     */
    public boolean isValid() {
        return valid;
    }

//     @Test
//     void validPreconditions_returnsTrueWhenValidatorIsValid() {
//         // ----- given ---------------------------------------------------------
//         String name = "someAppenderRef";
//         Attributes attributes = mock(Attributes.class);
//         SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
//         AppenderRefAction action = new AppenderRefAction();
//         // Mock the construction of PreconditionValidator
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, constructionContext) -> {
//             // The validator should report a valid state
//             when(mock.isValid()).thenReturn(true);
//             // validateRefAttribute does nothing (i.e. does not throw)
//             doNothing().when(mock).validateRefAttribute();
//         })) {
//             // ----- when ---------------------------------------------------------
//             boolean result = action.validPreconditions(ctx, name, attributes);
//             // ----- then ---------------------------------------------------------
//             assertTrue(result, "Method should return true when validator is valid");
//             // Exactly one validator must have been created
//             assertEquals(1, mocked.constructed().size(), "A single PreconditionValidator instance should be constructed");
//             PreconditionValidator validatorInstance = mocked.constructed().get(0);
//             // Verify the expected interactions on the validator
//             verify(validatorInstance, times(1)).validateRefAttribute();
//             verify(validatorInstance, times(1)).isValid();
//         }
//     }

//     @Test
//     void validPreconditions_returnsFalseWhenValidatorIsInvalid() {
//         // ----- given ---------------------------------------------------------
//         String name = "anotherAppenderRef";
//         Attributes attributes = mock(Attributes.class);
//         SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
//         AppenderRefAction action = new AppenderRefAction();
//         // Mock the construction of PreconditionValidator
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, constructionContext) -> {
//             // The validator reports an invalid state
//             when(mock.isValid()).thenReturn(false);
//             doNothing().when(mock).validateRefAttribute();
//         })) {
//             // ----- when ---------------------------------------------------------
//             boolean result = action.validPreconditions(ctx, name, attributes);
//             // ----- then ---------------------------------------------------------
//             assertFalse(result, "Method should return false when validator is invalid");
//             // Verify a validator was created and the expected calls happened
//             assertEquals(1, mocked.constructed().size(), "A single PreconditionValidator instance should be constructed");
//             PreconditionValidator validatorInstance = mocked.constructed().get(0);
//             verify(validatorInstance, times(1)).validateRefAttribute();
//             verify(validatorInstance, times(1)).isValid();
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("validRefAttributeScenarios")
//     void validPreconditions_validRefScenarios(String interconKind, String name, String refValue, boolean expectedResult, String description) {
//         // ----- given ---------------------------------------------------------
//         SaxEventInterpretationContext ctx = "valid".equals(interconKind) ? mockInterconValid() : null;
//         Attributes attrs = attributesForScenario(refValue);
//         AppenderRefAction action = new AppenderRefAction();
//         // Mock the construction of PreconditionValidator to force a true result.
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, constructionContext) -> {
//             when(mock.isValid()).thenReturn(expectedResult);
//             doNothing().when(mock).validateRefAttribute();
//         })) {
//             // ----- when ---------------------------------------------------------
//             boolean result = action.validPreconditions(ctx, name, attrs);
//             // ----- then ---------------------------------------------------------
//             assertEquals(expectedResult, result, description);
//             assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be constructed");
//             PreconditionValidator validator = mocked.constructed().get(0);
//             verify(validator, times(1)).validateRefAttribute();
//             verify(validator, times(1)).isValid();
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("invalidRefAttributeScenarios")
//     void validPreconditions_invalidRefScenarios(String interconKind, String name, String refValue, boolean expectedResult, String description) {
//         // ----- given ---------------------------------------------------------
//         SaxEventInterpretationContext ctx = "valid".equals(interconKind) ? mockInterconValid() : null;
//         Attributes attrs = attributesForScenario(refValue);
//         AppenderRefAction action = new AppenderRefAction();
//         // Mock the construction of PreconditionValidator to force a false result.
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, constructionContext) -> {
//             when(mock.isValid()).thenReturn(expectedResult);
//             doNothing().when(mock).validateRefAttribute();
//         })) {
//             // ----- when ---------------------------------------------------------
//             boolean result = action.validPreconditions(ctx, name, attrs);
//             // ----- then ---------------------------------------------------------
//             assertEquals(expectedResult, result, description);
//             assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be constructed");
//             PreconditionValidator validator = mocked.constructed().get(0);
//             verify(validator, times(1)).validateRefAttribute();
//             verify(validator, times(1)).isValid();
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("nullOrMissingParameterScenarios")
//     void validPreconditions_nullOrMissingParameters(String interconKind, String name, String refValue, boolean expectedResult, String description) {
//         // ----- given ---------------------------------------------------------
//         SaxEventInterpretationContext ctx = "valid".equals(interconKind) ? mockInterconValid() : ("null".equals(interconKind) ? null : null);
//         Attributes attrs = attributesForScenario(refValue);
//         AppenderRefAction action = new AppenderRefAction();
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, constructionContext) -> {
//             when(mock.isValid()).thenReturn(expectedResult);
//             doNothing().when(mock).validateRefAttribute();
//         })) {
//             // ----- when ---------------------------------------------------------
//             boolean result = action.validPreconditions(ctx, name, attrs);
//             // ----- then ---------------------------------------------------------
//             assertEquals(expectedResult, result, description);
//             assertEquals(1, mocked.constructed().size(), "A PreconditionValidator should still be constructed even when parameters are null");
//             PreconditionValidator validator = mocked.constructed().get(0);
//             verify(validator, times(1)).validateRefAttribute();
//             verify(validator, times(1)).isValid();
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("incorrectElementNameScenarios")
//     void validPreconditions_incorrectElementName(String interconKind, String name, String refValue, boolean expectedResult, String description) {
//         // ----- given ---------------------------------------------------------
//         SaxEventInterpretationContext ctx = "valid".equals(interconKind) ? mockInterconValid() : null;
//         Attributes attrs = attributesForScenario(refValue);
//         AppenderRefAction action = new AppenderRefAction();
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, constructionContext) -> {
//             when(mock.isValid()).thenReturn(expectedResult);
//             doNothing().when(mock).validateRefAttribute();
//         })) {
//             // ----- when ---------------------------------------------------------
//             boolean result = action.validPreconditions(ctx, name, attrs);
//             // ----- then ---------------------------------------------------------
//             assertEquals(expectedResult, result, description);
//             assertEquals(1, mocked.constructed().size(), "Validator should be constructed even with an unexpected element name");
//             PreconditionValidator validator = mocked.constructed().get(0);
//             verify(validator, times(1)).validateRefAttribute();
//             verify(validator, times(1)).isValid();
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("constructorArgumentExceptionScenarios")
//     void validPreconditions_constructorArgumentExceptions(String interconKind, String name, String refValue, Class<? extends Exception> expectedException, String description) {
//         // ----- given ---------------------------------------------------------
//         SaxEventInterpretationContext ctx = "valid".equals(interconKind) ? mockInterconValid() : null;
//         Attributes attrs = attributesForScenario(refValue);
//         AppenderRefAction action = new AppenderRefAction();
//         // No mocking of PreconditionValidator – we want the real constructor to run.
//         // ----- when & then -----------------------------------------------
//         Exception ex = assertThrows(expectedException, () -> action.validPreconditions(ctx, name, attrs), description);
//         // ensure an informative message is present
//         assertNotNull(ex.getMessage());
//     }
}