package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
class PreconditionValidatorIsValidTest extends ContextAwareBase {

//     @Mock
//     ContextAware // the “origin” passed to the constructor
    originMock;

//     @Mock
    Context // returned by originMock.getContext()
    contextMock;

//     @Mock
    SaxEventInterpretationContext // parsing‑session context
    interconMock;

//     @Mock
    Attributes // XML attributes supplied to the validator
    attributesMock;

    /**
     * Instance under test.
     */
    PreconditionValidator validator;

    /**
     * The parsing‑session context (not used by the tests but required by the API).
     */
    private final SaxEventInterpretationContext intercon;

    /**
     * The XML tag name that is being validated – used only for error messages.
     */
    private final String tagName;

    /**
     * The XML attributes supplied to the tag.
     */
    private final Attributes attributes;

    /**
     * Flag indicating whether the validator is still in a valid state.
     */
    private boolean valid = true;

//     @BeforeEach
    void setUp() {
        // ContextAwareBase (the superclass of PreconditionValidator) calls
        // origin.getContext() in its constructor, therefore we must stub that call.
        when(originMock.getContext()).thenReturn(contextMock);
        // Create a fresh validator for each test.
        validator = new PreconditionValidator(originMock, interconMock, "testTag", attributesMock);
    }

//     @AfterEach
    void tearDown() {
        // aid GC and avoid accidental reuse
        validator = null;
    }

    /**
     * Supplies the combinations of field values and expected outcomes for the
     * parameterised test.
     */
//     private static Stream<Arguments> validStateProvider() {
//         return Stream.of(Arguments.of(true, true), Arguments.of(false, false), Arguments.of(true, true));
//     }

    /**
     * Returns {@code true} if no validation error has been recorded.
     */
    public boolean isValid() {
        return valid;
    }

    /**
     * Validates that the {@code ref} attribute, if present, is non‑empty.
     *
     * @return {@code this} for method‑chaining
     */
//     public PreconditionValidator validateRefAttribute() {
//         String ref = attributes.getValue("ref");
//         // If the attribute is absent (null) we do **nothing** – it is not an error.
//         // If it is present but empty, that is a configuration error.
//         if (ref != null && ref.isEmpty()) {
//             addError("The \"ref\" attribute of <" + tagName + "> must not be empty.");
//             valid = false;
//         }
//         return this;
//     }

    /**
     * Validates that the {@code name} attribute, if present, is non‑empty.
     *
     * @return {@code this} for method‑chaining
     */
//     public PreconditionValidator validateNameAttribute() {
//         String name = attributes.getValue("name");
//         // Same semantics as {@link #validateRefAttribute()}.
//         if (name != null && name.isEmpty()) {
//             addError("The \"name\" attribute of <" + tagName + "> must not be empty.");
//             valid = false;
//         }
//         return this;
//     }

    /**
     * Validates that the element has **zero** attributes.
     *
     * @return {@code this} for method‑chaining
     */
//     public PreconditionValidator validateZeroAttributes() {
//         if (attributes.getLength() != 0) {
//             addError("The <" + tagName + "> element must not have any attributes.");
//             valid = false;
//         }
//         return this;
//     }

    /**
     * Validates that exactly one of the supplied attribute names is present
     * (and non‑empty).  If more than one is present, or none are present, the
     * validator becomes invalid.
     *
     * @param attributeNames the attribute names to check
     * @return {@code this} for method‑chaining
     */
//     public PreconditionValidator validateOneAttribute(String... attributeNames) {
//         int presentCount = 0;
//         for (String name : attributeNames) {
//             String value = attributes.getValue(name);
//             if (value != null && !value.isEmpty()) {
//                 presentCount++;
//             }
//         }
//         if (presentCount != 1) {
//             addError("Exactly one of " + String.join(", ", attributeNames) + " must be set on <" + tagName + ">.");
//             valid = false;
//         }
//         return this;
//     }

    /**
     * A newly constructed validator must be in a valid state.
     */
//     @Test
//     void isValid_returnsTrueImmediatelyAfterConstruction() {
//         assertTrue(validator.isValid(), "A freshly created PreconditionValidator should be valid");
//     }

    /**
     * Validation helpers should not flip the valid flag when the mock attributes are benign.
     */
//     @Test
//     void isValid_returnsTrueAfterValidateRefAttribute() {
//         validator.validateRefAttribute();
//         assertTrue(validator.isValid(), "validateRefAttribute should not set the validator to invalid when attributes are benign");
//     }

    /**
     * Another validation helper – same expectation as above.
     */
//     @Test
//     void isValid_returnsTrueAfterValidateNameAttribute() {
//         validator.validateNameAttribute();
//         assertTrue(validator.isValid(), "validateNameAttribute should leave the validator in a valid state for the default mock setup");
//     }

    /**
     * Parameterised test that manipulates the internal {@code valid} flag via reflection.
     * This verifies that {@code isValid()} always reflects the current value of the field,
     * regardless of how the field was changed.
     */
//     @ParameterizedTest(name = "When valid is set to {0} → isValid() returns {1}")
//     @MethodSource("validStateProvider")
//     void isValid_reflectivelySetsValidField(boolean setTo, boolean expected) throws Exception {
//         Field validField = PreconditionValidator.class.getDeclaredField("valid");
//         validField.setAccessible(true);
//         validField.setBoolean(validator, setTo);
//         assertEquals(expected, validator.isValid(), () -> "After setting `valid` to " + setTo + " via reflection, isValid() should return " + expected);
//     }
}