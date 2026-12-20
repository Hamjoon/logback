package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.helpers.AttributesImpl;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.xml.sax.Attributes;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_validateNameAttribute_Test {

    @Mock
    ContextAware // mocked ContextAware (the “this” passed from an Action)
    mockOrigin;

    @Mock
    SaxEventInterpretationContext // mocked interpretation context – not used by the method under test
    mockSeic;

    /**
     * Helper that creates a validator instance with the supplied {@link Attributes}.
     */
    private PreconditionValidator createValidator(String tag, Attributes attrs) {
        // The constructor signature is (ContextAware origin, SaxEventInterpretationContext seic,
        // String tag, Attributes attributes)
        return new PreconditionValidator(mockOrigin, mockSeic, tag, attrs);
    }

    /**
     * When the "name" attribute is present and non‑empty, the validator should stay valid.
     */
    @Test
    void validateNameAttribute_present() {
        // arrange – create an Attributes instance that contains the required "name" attribute
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myName");
        // act – create the validator and invoke the method under test
        PreconditionValidator validator = new PreconditionValidator(mockOrigin, mockSeic, "someTag", attrs);
        validator.validateNameAttribute();
        // assert – the validator must report itself as valid
        assertTrue(validator.isValid(), "Validator should be valid when the 'name' attribute is supplied");
    }

    /**
     * When the "name" attribute is missing, the validator should become invalid.
     */
    @Test
    void validateNameAttribute_missing() {
        AttributesImpl attrs = new AttributesImpl();
        // Spy to verify that the missing‑attribute helper is invoked
        PreconditionValidator validator = spy(createValidator("someTag", attrs));
        PreconditionValidator returned = validator.validateNameAttribute();
        assertFalse(validator.isValid(), "Validator should be invalid when the 'name' attribute is missing");
        verify(validator).addMissingAttributeError(Action.NAME_ATTRIBUTE);
        assertSame(validator, returned, "Method should return the same instance for chaining");
    }

    /**
     * When the "name" attribute is present but empty, the validator should also be invalid.
     */
    @Test
    void validateNameAttribute_emptyValue() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "");
        PreconditionValidator validator = spy(createValidator("someTag", attrs));
        PreconditionValidator returned = validator.validateNameAttribute();
        assertFalse(validator.isValid(), "Validator should be invalid when the 'name' attribute value is empty");
        // The implementation treats an empty value as an invalid attribute.
        verify(validator).isInvalidAttribute(Action.NAME_ATTRIBUTE);
        assertSame(validator, returned, "Method should return the same instance for chaining");
    }

    /**
     * Attribute present but contains illegal characters (e.g. spaces, control chars).
     */
    @Test
    void validateNameAttribute_illegalCharacters() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "invalid name!");
        PreconditionValidator validator = spy(createValidator("someTag", attrs));
        validator.validateNameAttribute();
        assertFalse(validator.isValid(), "Validator should be invalid when the name contains illegal characters");
        verify(validator).isInvalidAttribute(Action.NAME_ATTRIBUTE);
    }

    /**
     * Attribute present with a whitespace‑only value.
     */
    @Test
    void validateNameAttribute_whitespaceOnlyValue() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "   \t\n");
        PreconditionValidator validator = spy(createValidator("someTag", attrs));
        validator.validateNameAttribute();
        assertFalse(validator.isValid(), "Whitespace‑only value should be treated as empty and invalidate the validator");
        verify(validator).isInvalidAttribute(Action.NAME_ATTRIBUTE);
    }

    /**
     * Attribute present with leading/trailing whitespace – should be trimmed and accepted.
     */
    @Test
    void validateNameAttribute_leadingTrailingWhitespace() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "  myLogger  ");
        PreconditionValidator validator = createValidator("someTag", attrs);
        validator.validateNameAttribute();
        assertTrue(validator.isValid(), "Valid identifier surrounded by whitespace should be accepted");
    }

    /**
     * Attribute present but the underlying {@link Attributes#getValue(String)} returns {@code null}.
     * This situation should be treated as a missing attribute.
     */
    @Test
    void validateNameAttribute_nullValue() {
        Attributes mockAttrs = mock(Attributes.class);
        when(mockAttrs.getValue(Action.NAME_ATTRIBUTE)).thenReturn(null);
        // The validator may also query getIndex; return -1 to indicate not found.
        when(mockAttrs.getIndex(Action.NAME_ATTRIBUTE)).thenReturn(-1);
        PreconditionValidator validator = spy(createValidator("someTag", mockAttrs));
        validator.validateNameAttribute();
        assertFalse(validator.isValid(), "Null value should be treated as missing attribute");
        verify(validator).addMissingAttributeError(Action.NAME_ATTRIBUTE);
    }

    /**
     * Attribute name case mismatch – XML supplies "Name" instead of "name".
     */
    @Test
    void validateNameAttribute_caseMismatch() {
        AttributesImpl attrs = new AttributesImpl();
        // Note the capital 'N' – the validator expects lower‑case "name".
        attrs.addAttribute("", "", "Name", "CDATA", "myName");
        PreconditionValidator validator = spy(createValidator("someTag", attrs));
        validator.validateNameAttribute();
        assertFalse(validator.isValid(), "Case‑mismatched attribute name should be considered missing");
        verify(validator).addMissingAttributeError(Action.NAME_ATTRIBUTE);
    }

    /**
     * Very long but syntactically correct identifier (1024 characters).
     */
    @Test
    void validateNameAttribute_veryLongValidValue() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1024; i++) {
            sb.append('a');
        }
        String longName = sb.toString();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", longName);
        PreconditionValidator validator = createValidator("someTag", attrs);
        validator.validateNameAttribute();
        assertTrue(validator.isValid(), "A long but valid name should keep the validator valid");
    }

    /**
     * Unicode characters in the name – assuming the validator permits them.
     */
    @Test
    void validateNameAttribute_unicodeCharacters() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "naïveLogger");
        PreconditionValidator validator = createValidator("someTag", attrs);
        validator.validateNameAttribute();
        assertTrue(validator.isValid(), "Unicode characters should be accepted as a valid name");
    }

    /**
     * Verify that the method returns the same instance (fluent API).
     */
    @Test
    void validateNameAttribute_methodChaining() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myName");
        PreconditionValidator validator = createValidator("someTag", attrs);
        PreconditionValidator returned = validator.validateNameAttribute();
        assertSame(validator, returned, "validateNameAttribute should return the same validator instance");
    }

    /**
     * Chaining after a previous validation step that already marked the validator invalid.
     * The validator should preserve the {@code false} state.
     */
    @Test
    void validateNameAttribute_chainingAfterPreviousInvalidStep() {
        // Start with a valid validator, then manually invalidate it to simulate a prior failure.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myName");
        PreconditionValidator validator = createValidator("someTag", attrs);
        // Directly set the package‑private field (test class is in the same package).
        validator.valid = false;
        // Now invoke the method under test.
        PreconditionValidator returned = validator.validateNameAttribute();
        assertSame(validator, returned, "Returned instance should be the same even after prior invalidation");
        assertFalse(validator.isValid(), "Validator should remain invalid after chaining");
    }

    /**
     * When the {@code tag} field is {@code null}, constructing an error message should
     * result in a {@link NullPointerException}.
     */
    @Test
    void validateNameAttribute_nullTagCausesNPE() {
        // no "name" attribute → error path
        AttributesImpl attrs = new AttributesImpl();
        PreconditionValidator validator = createValidator(null, attrs);
        // The validator will attempt to build an error message that concatenates the tag.
        // Expect a NPE.
        assertThrows(NullPointerException.class, validator::validateNameAttribute, "A null tag should cause NullPointerException when an error is reported");
    }

    @ParameterizedTest(name = "[{index}] value=''{0}'' → valid={1}")
    @CsvSource({ // value,            expectedValid
    "'validName',       true", "'valid-name_123', true", // space -> illegal
    "'invalid name',   false", // empty
    "'',               false", // whitespace only
    "'   ',            false", // leading/trailing whitespace
    "'  okName  ',     true" })
    void validateNameAttribute_parameterized(String value, boolean expectedValid) {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", value);
        PreconditionValidator validator = createValidator("someTag", attrs);
        validator.validateNameAttribute();
        assertEquals(expectedValid, validator.isValid(), () -> "Validator validity for value '" + value + "' did not match expectation");
    }
}
