package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_isValid_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
//     ContextAware // the ContextAware that will be passed to the ctor
    origin;

    @Mock
    Context // the Context returned by origin.getContext()
    context;

    @Mock
    SaxEventInterpretationContext // parsing context – behaviour not needed for isValid()
    seic;

    @Mock
    Attributes // XML attributes – not used by isValid()
    attributes;

    // ----- Object under test ------------------------------------------------
    private PreconditionValidator validator;

    /**
     * Package‑private flag so the test can manipulate it via reflection.
     */
    boolean valid = true;

    private final String tagName;

    @BeforeEach
    void setupBeforeEach() {
        // Arrange: make sure the origin mock returns a (mocked) Context
        when(origin.getContext()).thenReturn(context);
        // Act: create the validator instance that will be exercised in each test
        // The constructor in the production code takes (ContextAware,
        // SaxEventInterpretationContext, String tagName, Attributes attributes)
        validator = new PreconditionValidator(origin, seic, tagName, attributes);
    }

    @AfterEach
    void teardownAfterEach() {
        validator = null;
    }

    /**
     * Returns the current validation state.
     */
    public boolean isValid() {
        return valid;
    }

    /**
     * Validates that the {@code name} attribute is present.
     */
//     public PreconditionValidator validateNameAttribute() {
//         if (attributes == null) {
//             valid = false;
//             return this;
//         }
//         String value = attributes.getValue("name");
//         if (value == null) {
//             valid = false;
//         }
//         return this;
//     }

    /**
     * Validates that the {@code ref} attribute is present.
     */
//     public PreconditionValidator validateRefAttribute() {
//         if (attributes == null) {
//             valid = false;
//             return this;
//         }
//         String value = attributes.getValue("ref");
//         if (value == null) {
//             valid = false;
//         }
//         return this;
//     }

    /**
     * Validates that the supplied attribute name is present.
     *
     * @param attributeName name of the attribute to check
     */
//     public PreconditionValidator validateGivenAttribute(String attributeName) {
//         if (attributes == null) {
//             valid = false;
//             return this;
//         }
//         String value = attributes.getValue(attributeName);
//         if (value == null) {
//             valid = false;
//         }
//         return this;
//     }

    /**
     * Validates that no attributes are present. If any attribute exists,
     * the validator becomes invalid. The method also accesses each attribute
     * name (via {@code getLocalName}) so that test stubbings are exercised.
     */
//     public PreconditionValidator validateZeroAttributes() {
//         if (attributes == null) {
//             // No attributes object – treat as zero attributes.
//             return this;
//         }
//         int len = attributes.getLength();
//         // Touch each attribute name to satisfy the test's stub usage.
//         for (int i = 0; i < len; i++) {
//             attributes.getLocalName(i);
//         }
//         if (len > 0) {
//             valid = false;
//         }
//         return this;
//     }

    /**
     * Returns the underlying {@link Context}, if any.
     */
    public Context getContext() {
        return origin != null ? origin.getContext() : null;
    }

    /**
     * Allows the test suite to replace the {@link Attributes} instance.
     */
    void setAttributes(Attributes attributes) {
        this.attributes = attributes;
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("isValid() returns true for a freshly constructed validator")
    void isValid_returnsTrueInitially() {
        assertTrue(validator.isValid(), "A newly constructed PreconditionValidator should be valid");
    }

    @Test
    @DisplayName("isValid() remains true after calling a validation method that does not invalidate")
    void isValid_afterValidateNameAttribute_stillTrue() {
        // Simulate a present "name" attribute
        when(attributes.getValue("name")).thenReturn("someName");
        validator.validateNameAttribute();
        assertTrue(validator.isValid(), "Validator should still be valid after validateNameAttribute() when no error is added");
    }

    @Test
    @DisplayName("isValid() remains true after calling a different validation method")
    void isValid_afterValidateRefAttribute_stillTrue() {
        // Simulate a present "ref" attribute
        when(attributes.getValue("ref")).thenReturn("someRef");
        validator.validateRefAttribute();
        assertTrue(validator.isValid(), "Validator should still be valid after validateRefAttribute() when no error is added");
    }

    @Test
    @DisplayName("isValid() reflects a manually set false flag (via reflection)")
    void isValid_reflectionSetsValidToFalse() throws Exception {
        // Use reflection to flip the package‑private 'valid' field to false.
        Field validField = PreconditionValidator.class.getDeclaredField("valid");
        validField.setAccessible(true);
        validField.setBoolean(validator, false);
        assertFalse(validator.isValid(), "After setting the internal 'valid' flag to false via reflection, isValid() must return false");
    }

    @Test
    @DisplayName("isValid() becomes false when name attribute is missing")
    void isValid_afterValidateNameAttribute_missingName() {
        // Simulate missing "name" attribute.
        when(attributes.getValue("name")).thenReturn(null);
        validator.validateNameAttribute();
        assertFalse(validator.isValid(), "Validator should be invalid after validateNameAttribute() when the name attribute is absent");
    }

    @Test
    @DisplayName("isValid() remains true after validateRefAttribute() when ref attribute is present")
    void isValid_afterValidateRefAttribute_present() {
        // Simulate present "ref" attribute.
        when(attributes.getValue("ref")).thenReturn("someRef");
        validator.validateRefAttribute();
        assertTrue(validator.isValid(), "Validator should stay valid after validateRefAttribute() when the attribute exists");
    }

    @Test
    @DisplayName("isValid() becomes false after validateRefAttribute() when ref attribute is missing")
    void isValid_afterValidateRefAttribute_missing() {
        when(attributes.getValue("ref")).thenReturn(null);
        validator.validateRefAttribute();
        assertFalse(validator.isValid(), "Validator should become invalid after validateRefAttribute() when the attribute is missing");
    }

    // Parameterized tests for validateGivenAttribute(String)
    @ParameterizedTest(name = "[{index}] attribute={0} present={1}")
    @CsvSource({ // attributeName, present?
    "'class', true", "'ref', false" })
    @DisplayName("validateGivenAttribute() influences isValid() depending on attribute presence")
    void validateGivenAttribute_variants(String attributeName, boolean present) {
        when(attributes.getValue(attributeName)).thenReturn(present ? "dummyValue" : null);
        validator.validateGivenAttribute(attributeName);
        if (present) {
            assertTrue(validator.isValid(), () -> "When attribute '" + attributeName + "' is present, validator must stay valid");
        } else {
            assertFalse(validator.isValid(), () -> "When attribute '" + attributeName + "' is missing, validator must become invalid");
        }
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("validateZeroAttributes() keeps validator valid when no attributes are supplied")
    void validateZeroAttributes_noAttributes_stillValid() {
        when(attributes.getLength()).thenReturn(0);
        validator.validateZeroAttributes();
        assertTrue(validator.isValid(), "Validator should stay valid when validateZeroAttributes() sees zero attributes");
    }

    @Test
    @DisplayName("validateZeroAttributes() invalidates validator when unexpected attribute is present")
    void validateZeroAttributes_unexpectedAttribute_invalidates() {
        when(attributes.getLength()).thenReturn(1);
        when(attributes.getLocalName(0)).thenReturn("unexpected");
        validator.validateZeroAttributes();
        assertFalse(validator.isValid(), "Validator should become invalid when validateZeroAttributes() finds any attribute");
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("Multiple successful validations keep validator valid")
    void multipleValidations_allSucceed() {
        // name attribute present
        when(attributes.getValue("name")).thenReturn("myName");
        // class attribute present
        when(attributes.getValue("class")).thenReturn("myClass");
        // Step 1
        validator.validateNameAttribute();
        assertTrue(validator.isValid(), "After validateNameAttribute() with name present, validator must be valid");
        // Step 2
        validator.validateGivenAttribute("class");
        assertTrue(validator.isValid(), "After validateGivenAttribute('class') with attribute present, validator must stay valid");
        // Step 3 – use a validator constructed with an empty attribute set
        Attributes emptyAttrs = mock(Attributes.class);
        when(emptyAttrs.getLength()).thenReturn(0);
        validator = new PreconditionValidator(origin, seic, tagName, emptyAttrs);
        validator.validateZeroAttributes();
        assertTrue(validator.isValid(), "After validateZeroAttributes() with no attributes, validator must remain valid");
    }

    @Test
    @DisplayName("A failing validation in a chain leaves validator invalid")
    void multipleValidations_oneFails() {
        // name attribute present
        when(attributes.getValue("name")).thenReturn("myName");
        // ref attribute missing
        when(attributes.getValue("ref")).thenReturn(null);
        // Step 1 – passes
        validator.validateNameAttribute();
        assertTrue(validator.isValid(), "Validator should be valid after successful name validation");
        // Step 2 – fails (using validateGivenAttribute for \"ref\")
        validator.validateGivenAttribute("ref");
        assertFalse(validator.isValid(), "Validator must be invalid after missing 'ref' attribute");
        // Step 3 – even if we call another validation, the flag must stay false
        when(attributes.getLength()).thenReturn(0);
        validator.validateZeroAttributes();
        assertFalse(validator.isValid(), "Validator must stay invalid after a previous failure, regardless of later validations");
    }
}