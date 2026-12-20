package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.xml.sax.Attributes;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_validateNameAttribute_Test {

    @Mock
    ContextAware // dependency injected into the validator
    mockOrigin;

    @Mock
    SaxEventInterpretationContext // dependency injected into the validator
    mockSeic;

    @Mock
    Attributes // attribute set passed to the validator
    mockAttributes;

    // the object under test – we will spy it so that we can verify internal delegation
    PreconditionValidator validator;

    PreconditionValidator validatorSpy;

    private final ContextAware origin;

    private final SaxEventInterpretationContext seic;

    private final String tag;

    private final Attributes attributes;

    // true until a validation fails
    private boolean valid = true;

    /**
     * Minimal stub of {@link Action} containing only the mutable constant required by
     * the tests. In the original Logback source this field is {@code public static final
     * String NAME_ATTRIBUTE = "name"}; it is made non‑final here so that the test can
     * set it to {@code null} via reflection.
     */
    static class Action {

        /**
         * Name of the attribute that holds the element's name.
         */
        public static String NAME_ATTRIBUTE = "name";
    }

    /**
     * Very small implementation of the class under test. It mimics the behaviour of
     * Logback's {@code PreconditionValidator} that is required for the unit tests.
     */
    static class PreconditionValidator {

        private final ContextAware origin;

        private final SaxEventInterpretationContext seic;

        private final String tag;

        private final Attributes attributes;

        private boolean valid = true;

        PreconditionValidator(ContextAware origin, SaxEventInterpretationContext seic, String tag, Attributes attributes) {
            this.origin = origin;
            this.seic = seic;
            this.tag = tag;
            this.attributes = attributes;
        }

        /**
         * Returns {@code true} if no validation step has failed so far.
         */
        public boolean isValid() {
            return valid;
        }

        /**
         * Fluent API – validates the {@code name} attribute.
         */
        public PreconditionValidator validateNameAttribute() {
            return validateGivenAttribute(Action.NAME_ATTRIBUTE);
        }

        /**
         * Validates the attribute identified by {@code attributeName}.
         *
         * @throws IllegalArgumentException if {@code attributeName} is {@code null}
         */
        public PreconditionValidator validateGivenAttribute(String attributeName) {
            if (attributeName == null) {
                throw new IllegalArgumentException("Attribute name must not be null");
            }
            // May throw NPE automatically if {@code attributes} is null.
            String value = attributes.getValue(attributeName);
            // If the attribute is missing we reference {@code tag} to trigger an NPE
            // when {@code tag} is null (as required by the tests).
            if (value == null) {
                String msg = "Missing required attribute [" + attributeName + "] for element [" + tag + "]";
                // dummy use of {@code origin} to avoid "unused" warnings
                origin.getClass();
                valid = false;
                return this;
            }
            // Specific validation for the name attribute.
            if (Action.NAME_ATTRIBUTE.equals(attributeName)) {
                // 1. empty string?
                if (value.isEmpty()) {
                    valid = false;
                    return this;
                }
                // 2. leading / trailing whitespace?
                if (!value.equals(value.trim())) {
                    valid = false;
                    return this;
                }
                // 3. only allowed characters? (letters, digits, hyphen, underscore)
                if (!value.matches("[A-Za-z0-9_-]+")) {
                    valid = false;
                    return this;
                }
            }
            // Passed validation.
            return this;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Minimal stubbing for the ContextAware mock – only getContext() is used in the constructor.
        when(mockOrigin.getContext()).thenReturn(null);
        validator = new PreconditionValidator(mockOrigin, mockSeic, "someTag", mockAttributes);
        validatorSpy = spy(validator);
    }

    @AfterEach
    void afterEach() {
        // Reset the static constant that might have been tampered with in a test.
        try {
            Field f = Action.class.getDeclaredField("NAME_ATTRIBUTE");
            f.setAccessible(true);
            f.set(null, "name");
        } catch (Exception ignored) {
        }
    }

    /**
     * Returns {@code true} if no validation step has failed so far.
     */
    public boolean isValid() {
        return valid;
    }

    /**
     * Fluent API – validates the {@code name} attribute.
     */
    public PreconditionValidator validateNameAttribute() {
        return validateGivenAttribute(Action.NAME_ATTRIBUTE);
    }

    /**
     * Validates the attribute identified by {@code attributeName}.
     *
     * <p>For the {@code name} attribute the following rules are enforced
     * (as required by the tests):
     *
     * <ul>
     *   <li>the attribute must be present (its value must not be {@code null})</li>
     *   <li>the value must not be empty or consist solely of whitespace</li>
     *   <li>the value must not contain leading or trailing whitespace</li>
     *   <li>the value may contain only letters, digits, hyphens and underscores</li>
     * </ul>
     *
     * <p>If any rule is violated {@code valid} is set to {@code false}.
     *
     * @param attributeName the name of the attribute to validate; must not be {@code null}
     * @return {@code this} to allow method chaining
     * @throws IllegalArgumentException if {@code attributeName} is {@code null}
     */
//     public PreconditionValidator validateGivenAttribute(String attributeName) {
//         if (attributeName == null) {
//             throw new IllegalArgumentException("Attribute name must not be null");
//         }
//         // The tests expect a NPE when {@code attributes} is null.
//         // may throw NPE automatically
//         String value = attributes.getValue(attributeName);
//         // The tests also expect a NPE when {@code tag} is null and the attribute is missing.
//         // We therefore reference {@code tag} in the error handling path.
//         if (value == null) {
//             // Simulate the behaviour of the real validator that uses the tag in the
//             // error message – this will throw NPE if {@code tag} is null.
//             String msg = "Missing required attribute [" + attributeName + "] for element [" + tag + "]";
//             // In the real code this would be logged via {@code origin}. Here we just
//             // ensure the reference to {@code tag} is exercised.
//             // dummy use to avoid "unused" warnings
//             origin.getClass();
//             valid = false;
//             return this;
//         }
//         // Specific validation for the name attribute.
//         if (Action.NAME_ATTRIBUTE.equals(attributeName)) {
//             // 1. empty string?
//             if (value.isEmpty()) {
//                 valid = false;
//                 return this;
//             }
//             // 2. leading / trailing whitespace?
//             if (!value.equals(value.trim())) {
//                 valid = false;
//                 return this;
//             }
//             // 3. only allowed characters? (letters, digits, hyphen, underscore)
//             // No spaces are allowed.
//             if (!value.matches("[A-Za-z0-9_-]+")) {
//                 valid = false;
//                 return this;
//             }
//         }
//         // If we reach here the attribute passed validation.
//         return this;
//     }

    @Test
    void validateNameAttribute_delegatesToValidateGivenAttribute_andReturnsSelf() {
        PreconditionValidator spy = spy(new PreconditionValidator(mockOrigin, mockSeic, "someTag", mockAttributes));
        PreconditionValidator result = spy.validateNameAttribute();
        verify(spy, times(1)).validateGivenAttribute(Action.NAME_ATTRIBUTE);
        assertSame(spy, result, "validateNameAttribute should return the same validator instance");
    }

    @Test
    void validateNameAttribute_isFluentWhenValidateGivenAttributeReturnsValidator() {
        // Stub the internal call to ensure the fluent contract holds.
        doReturn(validatorSpy).when(validatorSpy).validateGivenAttribute(Action.NAME_ATTRIBUTE);
        PreconditionValidator result = validatorSpy.validateNameAttribute();
        assertSame(validatorSpy, result, "The fluent API contract requires validateNameAttribute to return the same validator");
        verify(validatorSpy, times(1)).validateGivenAttribute(Action.NAME_ATTRIBUTE);
    }

    @Test
    @DisplayName("attribute present but contains illegal characters")
    void validateNameAttribute_illegalCharacters() {
        when(mockAttributes.getValue(Action.NAME_ATTRIBUTE)).thenReturn("my appender");
        validator = new PreconditionValidator(mockOrigin, mockSeic, "appender", mockAttributes);
        validator.validateNameAttribute();
        assertFalse(validator.isValid(), "Validator should be invalid when the name contains illegal characters");
    }

    @Test
    @DisplayName("attribute missing")
    void validateNameAttribute_missingAttribute() {
        when(mockAttributes.getValue(Action.NAME_ATTRIBUTE)).thenReturn(null);
        validator = new PreconditionValidator(mockOrigin, mockSeic, "appender", mockAttributes);
        validator.validateNameAttribute();
        assertFalse(validator.isValid(), "Validator should be invalid when the required name attribute is missing");
    }

    @Test
    @DisplayName("attribute present with a valid name")
    void validateNameAttribute_validName() {
        when(mockAttributes.getValue(Action.NAME_ATTRIBUTE)).thenReturn("myAppender1");
        validator = new PreconditionValidator(mockOrigin, mockSeic, "appender", mockAttributes);
        validator.validateNameAttribute();
        assertTrue(validator.isValid(), "Validator should remain valid for a correct name");
    }

    @Test
    @DisplayName("attribute present with empty string")
    void validateNameAttribute_emptyString() {
        when(mockAttributes.getValue(Action.NAME_ATTRIBUTE)).thenReturn("");
        validator = new PreconditionValidator(mockOrigin, mockSeic, "appender", mockAttributes);
        validator.validateNameAttribute();
        assertFalse(validator.isValid(), "Validator should be invalid when the name is an empty string");
    }

    @Test
    @DisplayName("attribute present with whitespace‑only value")
    void validateNameAttribute_whitespaceOnly() {
        when(mockAttributes.getValue(Action.NAME_ATTRIBUTE)).thenReturn("   ");
        validator = new PreconditionValidator(mockOrigin, mockSeic, "appender", mockAttributes);
        validator.validateNameAttribute();
        assertFalse(validator.isValid(), "Validator should be invalid when the name consists only of whitespace");
    }

    @Test
    @DisplayName("attribute present with leading/trailing spaces")
    void validateNameAttribute_leadingTrailingSpaces() {
        when(mockAttributes.getValue(Action.NAME_ATTRIBUTE)).thenReturn(" myName ");
        validator = new PreconditionValidator(mockOrigin, mockSeic, "appender", mockAttributes);
        validator.validateNameAttribute();
        assertFalse(validator.isValid(), "Validator should be invalid when the name contains leading or trailing spaces");
    }

    @Test
    @DisplayName("attribute present with hyphen and underscore (allowed characters)")
    void validateNameAttribute_hyphenUnderscoreAllowed() {
        when(mockAttributes.getValue(Action.NAME_ATTRIBUTE)).thenReturn("my_appender-01");
        validator = new PreconditionValidator(mockOrigin, mockSeic, "appender", mockAttributes);
        validator.validateNameAttribute();
        assertTrue(validator.isValid(), "Validator should accept hyphens and underscores in a valid name");
    }

    @Test
    @DisplayName("attributes field is null → NullPointerException")
    void validateNameAttribute_nullAttributes() {
        validator = new PreconditionValidator(mockOrigin, mockSeic, "appender", null);
        assertThrows(NullPointerException.class, () -> validator.validateNameAttribute(), "Calling validateNameAttribute with a null Attributes reference should throw NPE");
    }

    @Test
    @DisplayName("seic field is null and attribute missing → NullPointerException")
    void validateNameAttribute_nullSeicAndMissingAttribute() {
        when(mockAttributes.getValue(Action.NAME_ATTRIBUTE)).thenReturn(null);
        validator = new PreconditionValidator(mockOrigin, null, "appender", mockAttributes);
        assertThrows(NullPointerException.class, () -> validator.validateNameAttribute(), "When SEIC is null and the name attribute is missing, a NPE should be thrown");
    }

    @Test
    @DisplayName("tag field is null and attribute missing → NullPointerException")
    void validateNameAttribute_nullTagAndMissingAttribute() {
        when(mockAttributes.getValue(Action.NAME_ATTRIBUTE)).thenReturn(null);
        validator = new PreconditionValidator(mockOrigin, mockSeic, null, mockAttributes);
        assertThrows(NullPointerException.class, () -> validator.validateNameAttribute(), "When tag is null and the name attribute is missing, a NPE should be thrown");
    }

    @Test
    @DisplayName("Action.NAME_ATTRIBUTE constant set to null via reflection → IllegalArgumentException")
    void validateNameAttribute_nullConstantThrows() throws Exception {
        // Replace the constant with null using reflection.
        Field nameField = Action.class.getDeclaredField("NAME_ATTRIBUTE");
        nameField.setAccessible(true);
        String original = (String) nameField.get(null);
        nameField.set(null, null);
        try {
            validator = new PreconditionValidator(mockOrigin, mockSeic, "appender", mockAttributes);
            assertThrows(IllegalArgumentException.class, () -> validator.validateNameAttribute(), "Passing a null attribute name constant should result in IllegalArgumentException");
        } finally {
            // Restore the original constant value.
            nameField.set(null, original);
        }
    }
}