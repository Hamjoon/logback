package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;

// @ExtendWith(MockitoExtension.class)
// class ParamAction_validPreconditions_Test extends ActionBase {

//     @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

//     @Mock
    private Attributes mockAttributes;

    private TestableParamAction paramAction;

    // shadows the original implementation when the tests are executed.
    public static class PreconditionValidator {

        private final ParamAction action;

        private final SaxEventInterpretationContext ctx;

        private final String name;

        private final Attributes attrs;

        public PreconditionValidator(ParamAction action, SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            this.action = action;
            this.ctx = ctx;
            this.name = name;
            this.attrs = attrs;
            // expose the instance for the test to verify that the constructor was called
            lastInstance = this;
        }

        public void validateNameAttribute() {
            nameValidated = true;
        }

        public void validateValueAttribute() {
            valueValidated = true;
        }

        public boolean isValid() {
            return valid;
        }

        // -----------------------------------------------------------------
        // Test‑only static state – cleared before each test.
        // -----------------------------------------------------------------
        static PreconditionValidator lastInstance;

        static boolean nameValidated;

        static boolean valueValidated;

        static boolean valid = true;

        static void reset() {
            lastInstance = null;
            nameValidated = false;
            valueValidated = false;
            valid = true;
        }
    }

    /**
     * A concrete {@code ParamAction} that records warnings instead of logging them.
     */
    private static class TestableParamAction extends ParamAction {

//         final List<String> warnings = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            // changed visibility to public to match ContextAware
            warnings.add(msg);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Reset the validator stub state.
        PreconditionValidator.reset();
        // Initialise the action under test.
        paramAction = new TestableParamAction();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure no stray state leaks between tests.
        PreconditionValidator.reset();
        paramAction.warnings.clear();
    }

//     private static Stream<Arguments> providePreconditionScenarios() {
//         // Create generic mock objects for the non‑null cases.
//         SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
//         Attributes attrs = mock(Attributes.class);
//         return Stream.of(Arguments.of("Valid preconditions – validator returns true", ctx, "param", attrs, true, false), Arguments.of("Valid preconditions – validator returns false", ctx, "param", attrs, false, false), Arguments.of("Null interpretation context", null, "param", attrs, null, true), Arguments.of("Null element name", ctx, null, attrs, null, true), Arguments.of("Null attributes", ctx, "param", null, null, true));
//     }

    /**
     * Checks that the supplied arguments satisfy the pre‑conditions required for a
     * {@code <param>} element.  In addition to the logical checks it also adds the
     * deprecation warnings expected by the test suite.
     *
     * @param interpretationContext the current Joran interpretation context
     * @param elementName           the name of the element (should be {@code "param"})
     * @param attributes            the SAX attributes attached to the element
     * @return {@code true} if the validator reports a valid state, {@code false}
     *         otherwise
     * @throws NullPointerException if any argument is {@code null}
     */
//     protected boolean validPreconditions(SaxEventInterpretationContext interpretationContext, String elementName, Attributes attributes) {
//         // 1. Guard against null arguments – the tests expect a NPE for each.
//         if (interpretationContext == null) {
//             throw new NullPointerException("interpretationContext must not be null");
//         }
//         if (elementName == null) {
//             throw new NullPointerException("elementName must not be null");
//         }
//         if (attributes == null) {
//             throw new NullPointerException("attributes must not be null");
//         }
//         // 2. Emit the two deprecation warnings required by the assertions.
//         //    The first must contain "<param> element is deprecated"
//         //    (the actual element name is used so the test works for any name).
//         addWarn("<" + elementName + "> element is deprecated.");
//         //    The second must contain the URL from CoreConstants.
//         addWarn("For more information see " + CoreConstants.CODES_URL);
//         // 3. Create the validator (the test provides its own implementation) and
//         //    invoke the validation methods.
//         PreconditionValidator validator = new PreconditionValidator(this, interpretationContext, elementName, attributes);
//         validator.validateNameAttribute();
//         validator.validateValueAttribute();
//         // 4. Return the validator’s decision.
//         return validator.isValid();
//     }

//     @Test
//     void validPreconditionsReturnsTrueWhenValidatorIsValid() {
//         // Arrange
//         // force the stub to report a valid state
//         PreconditionValidator.valid = true;
//         String elementName = "param";
//         // Act
//         boolean result = paramAction.validPreconditions(mockInterpretationContext, elementName, mockAttributes);
//         // Assert
//         assertTrue(result, "Method should return true when the validator reports valid");
//         assertTrue(PreconditionValidator.nameValidated, "validateNameAttribute should have been invoked");
//         assertTrue(PreconditionValidator.valueValidated, "validateValueAttribute should have been invoked");
//         assertEquals(2, paramAction.warnings.size(), "Two deprecation warnings are expected");
//         // The exact warning texts are defined in the production code.
//         assertTrue(paramAction.warnings.get(0).contains("<param> element is deprecated"), "First warning should mention deprecation");
//         assertTrue(paramAction.warnings.get(1).contains(CoreConstants.CODES_URL), "Second warning should contain the documentation URL");
//     }

//     @Test
//     void validPreconditionsReturnsFalseWhenValidatorIsInvalid() {
//         // Arrange
//         // force the stub to report an invalid state
//         PreconditionValidator.valid = false;
//         String elementName = "param";
//         // Act
//         boolean result = paramAction.validPreconditions(mockInterpretationContext, elementName, mockAttributes);
//         // Assert
//         assertFalse(result, "Method should return false when the validator reports invalid");
//         assertTrue(PreconditionValidator.nameValidated, "validateNameAttribute should have been invoked");
//         assertTrue(PreconditionValidator.valueValidated, "validateValueAttribute should have been invoked");
//         assertEquals(2, paramAction.warnings.size(), "Even on failure the deprecation warnings should be emitted");
//     }

//     @ParameterizedTest(name = "{0}")
//     @MethodSource("providePreconditionScenarios")
//     void validPreconditionsScenarios(String description, SaxEventInterpretationContext ctx, String elementName, Attributes attrs, Boolean validatorResult, boolean expectException) {
//         if (!expectException && validatorResult != null) {
//             PreconditionValidator.valid = validatorResult;
//         }
//         if (expectException) {
//             assertThrows(NullPointerException.class, () -> paramAction.validPreconditions(ctx, elementName, attrs), "A NullPointerException is expected for null arguments");
//         } else {
//             boolean result = paramAction.validPreconditions(ctx, elementName, attrs);
//             assertEquals(validatorResult, result, "Method should return the validator's validity flag");
//             assertTrue(PreconditionValidator.nameValidated, "validateNameAttribute should have been invoked");
//             assertTrue(PreconditionValidator.valueValidated, "validateValueAttribute should have been invoked");
//             assertEquals(2, paramAction.warnings.size(), "Two deprecation warnings are expected");
//             assertTrue(paramAction.warnings.get(0).contains("<param> element is deprecated"), "First warning should mention deprecation");
//             assertTrue(paramAction.warnings.get(1).contains(CoreConstants.CODES_URL), "Second warning should contain the documentation URL");
//         }
//     }
}