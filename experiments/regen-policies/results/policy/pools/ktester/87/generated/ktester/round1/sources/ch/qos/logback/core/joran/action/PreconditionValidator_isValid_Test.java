package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.xml.sax.Attributes;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_isValid_Test {

    @Mock
    ContextAware // the origin passed to the validator
    origin;

    @Mock
    Context // context returned by origin.getContext()
    context;

    @Mock
    SaxEventInterpretationContext // parsing context
    seic;

    @Mock
    Attributes // XML attributes supplied to the validator
    attributes;

    /**
     * The Joran parsing context – not used directly in the simplified validator.
     */
    private final SaxEventInterpretationContext interpretationContext;

    /**
     * The name of the XML tag that is being validated.
     */
    private final String tagName;

    // package‑private so tests can manipulate it directly
    boolean valid = true;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the validator can obtain a non‑null Context from the origin.
        when(origin.getContext()).thenReturn(context);
        // Ensure the validator can obtain a non‑null Context from the origin.
        when(origin.getContext()).thenReturn(context);
        // The validator expects a non‑null Context from the origin.
        when(origin.getContext()).thenReturn(context);
    }

    /**
     * Returns {@code true} if no validation error has been recorded.
     */
    public boolean isValid() {
        return valid;
    }

    /**
     * Validates the optional {@code ref} attribute.  If the attribute is present
     * but empty, an error is recorded; otherwise the method does nothing.
     *
     * @return {@code this} for method‑chaining
     */
//     public PreconditionValidator validateRefAttribute() {
//         String ref = attributes.getValue("ref");
//         // Only complain when the attribute is present and its value is illegal.
//         if (ref != null && ref.isEmpty()) {
//             addError(String.format("The \"%s\" attribute of <%s> must not be empty.", "ref", tagName));
//             valid = false;
//         }
//         return this;
//     }

    /**
     * Validates the optional {@code name} attribute.  If the attribute is present
     * but empty, an error is recorded; otherwise the method does nothing.
     *
     * @return {@code this} for method‑chaining
     */
//     public PreconditionValidator validateNameAttribute() {
//         String name = attributes.getValue("name");
//         if (name != null && name.isEmpty()) {
//             addError(String.format("The \"%s\" attribute of <%s> must not be empty.", "name", tagName));
//             valid = false;
//         }
//         return this;
//     }

    /**
     * Validates the optional {@code class} attribute.  If the attribute is present
     * but empty, an error is recorded; otherwise the method does nothing.
     *
     * @return {@code this} for method‑chaining
     */
//     public PreconditionValidator validateClassAttribute() {
//         String className = attributes.getValue("class");
//         if (className != null && className.isEmpty()) {
//             addError(String.format("The \"%s\" attribute of <%s> must not be empty.", "class", tagName));
//             valid = false;
//         }
//         return this;
//     }

    /**
     * Convenience method that records an error through the {@code origin}
     * component.
     *
     * @param msg the error message
     */
    private void addError(String msg) {
        // The ContextAware contract guarantees that {@code addError} exists.
        origin.addError(msg);
    }

    /**
     * Example of a validation that checks that *exactly* one of a set of
     * attributes is present.  The implementation follows the same “do‑nothing
     * on missing” philosophy as the other methods.
     *
     * @param attributeNames attribute names that are mutually exclusive
     * @return {@code this}
     */
//     public PreconditionValidator validateExactlyOneOf(String... attributeNames) {
//         int presentCount = 0;
//         for (String name : attributeNames) {
//             if (attributes.getValue(name) != null) {
//                 presentCount++;
//             }
//         }
//         if (presentCount != 1) {
//             addError(String.format("Exactly one of %s must be set on <%s>, but %d were found.", String.join("/", attributeNames), tagName, presentCount));
//             valid = false;
//         }
//         return this;
//     }

    /**
     * Example of a validation that checks that *no* attributes are present.
     *
     * @return {@code this}
     */
//     public PreconditionValidator validateZeroAttributes() {
//         if (attributes.getLength() > 0) {
//             addError(String.format("No attributes are allowed on <%s>, but %d were found.", tagName, attributes.getLength()));
//             valid = false;
//         }
//         return this;
//     }

    /**
     * Example of a generic attribute validator used by the original code.
     *
     * @param attributeName the attribute to validate
     * @return {@code this}
     */
//     public PreconditionValidator validateGivenAttribute(String attributeName) {
//         // In the original implementation this method performed more complex
//         // checks; here we simply ensure that the attribute, if present, is not
//         // empty.
//         String value = attributes.getValue(attributeName);
//         if (value != null && value.isEmpty()) {
//             addError(String.format("The \"%s\" attribute of <%s> must not be empty.", attributeName, tagName));
//             valid = false;
//         }
//         return this;
//     }

    /**
     * By default the {@code valid} flag is {@code true}, therefore {@code isValid()}
     * should return {@code true} immediately after construction.
     */
    @Test
    void isValid_returnsTrueByDefault() {
        // Arrange
        String tagName = "someTag";
        PreconditionValidator validator = new PreconditionValidator(origin, seic, tagName, attributes);
        // Act & Assert
        assertTrue(validator.isValid(), "isValid() should return true when the validator is freshly constructed");
    }

    /**
     * When the internal {@code valid} flag is manually set to {@code false},
     * {@code isValid()} must reflect that change.
     */
    @Test
    void isValid_returnsFalseWhenValidFlagIsSetToFalse() {
        // Arrange
        String tagName = "anotherTag";
        PreconditionValidator validator = new PreconditionValidator(origin, seic, tagName, attributes);
        // Directly manipulate the package‑private field (the test resides in the same package).
        validator.valid = false;
        // Act & Assert
        assertFalse(validator.isValid(), "isValid() should return false after the internal flag is set to false");
    }

    /**
     * Demonstrates that calling a validation method does not unintentionally
     * change the result of {@code isValid()} when the validator remains in its
     * default state. The concrete validation methods are not exercised here
     * because their implementations are outside the scope of this unit test.
     */
    @Test
    void isValid_afterCallingValidateMethods_stillReflectsCurrentFlag() {
        // Arrange
        String tagName = "testTag";
        PreconditionValidator validator = new PreconditionValidator(origin, seic, tagName, attributes);
        // Mock attribute behaviour: no attributes are present.
        when(attributes.getLength()).thenReturn(0);
        when(attributes.getValue("ref")).thenReturn(null);
        when(attributes.getValue("name")).thenReturn(null);
        when(attributes.getValue("class")).thenReturn(null);
        assertTrue(validator.isValid(), "Precondition should be valid before any validation calls");
        // Act – invoke a few validation methods. No errors should be recorded.
        validator.validateRefAttribute().validateNameAttribute().validateClassAttribute();
        // Assert – the flag should still be true because no error was recorded.
        assertTrue(validator.isValid(), "isValid() should still return true after validation methods when no error was recorded");
    }
}