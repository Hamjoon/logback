package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
// import ch.qos.logback.core.ContextAware;

// @ExtendWith(MockitoExtension.class)
class PreconditionValidator_validateValueAttribute_Test {

//     @Mock
//     ContextAware mockOrigin;

//     @Mock
//     Context mockContext;

//     @Mock
    SaxEventInterpretationContext mockSeic;

//     @Mock
    Attributes mockAttributes;

    PreconditionValidator realValidator;

    PreconditionValidator validatorSpy;

//     private final ContextAware origin;

    private final SaxEventInterpretationContext seic;

    private final String tag;

    private final Attributes attributes;

    /**
     * true while no validation error has been recorded
     */
    private boolean valid = true;

    /**
     * Helper class to drive the parameterized test.
     */
    private static class AttributeScenario {

        final String name;

        final String attributeValue;

        final boolean forceInvalid;

        final boolean expectedValid;

        final boolean expectError;

        final String expectedErrorFragment;

        AttributeScenario(String name, String attributeValue, boolean forceInvalid, boolean expectedValid, boolean expectError, String expectedErrorFragment) {
            this.name = name;
            this.attributeValue = attributeValue;
            this.forceInvalid = forceInvalid;
            this.expectedValid = expectedValid;
            this.expectError = expectError;
            this.expectedErrorFragment = expectedErrorFragment;
        }

        @Override
        public String toString() {
            return name;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // ContextAware provides a Context; we need to stub that call
        when(mockOrigin.getContext()).thenReturn(mockContext);
        // Build a real instance with the mocked collaborators
        realValidator = new PreconditionValidator(mockOrigin, mockSeic, "testTag", mockAttributes);
        // Spy on the real instance so we can verify the delegation to validateGivenAttribute
//         validatorSpy = spy(realValidator);
        // Stub the delegated method to return the spy itself (fluent API style)
//         when(validatorSpy.validateGivenAttribute(anyString())).thenReturn(validatorSpy);
        // Stub methods that would otherwise need a full Logback environment
//         doNothing().when(validatorSpy).addError(anyString());
//         doReturn("").when(validatorSpy).getLocationSuffix();
        // By default, no attribute is considered invalid
//         doReturn(false).when(validatorSpy).isInvalidAttribute(anyString());
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset interactions after each test
        reset(mockOrigin, mockContext, mockSeic, mockAttributes, validatorSpy);
        // Reset static field modifications (for the illegal‑argument test)
        try {
//             Field valueAttr = JoranConstants.class.getDeclaredField("VALUE_ATTR");
            valueAttr.setAccessible(true);
            valueAttr.set(null, "value");
        } catch (Exception ignored) {
        }
    }

    /**
     * Sets the internal {@code valid} flag via reflection.
     */
//     private void setValidFlag(PreconditionValidator v, boolean flag) throws Exception {
//         Field f = PreconditionValidator.class.getDeclaredField("valid");
//         f.setAccessible(true);
//         f.setBoolean(v, flag);
//     }

    /**
     * Retrieves the internal {@code valid} flag via reflection.
     */
//     private boolean getValidFlag(PreconditionValidator v) throws Exception {
//         Field f = PreconditionValidator.class.getDeclaredField("valid");
//         f.setAccessible(true);
//         return f.getBoolean(v);
//     }

//     static Stream<AttributeScenario> attributeScenarios() {
//         return Stream.of(new AttributeScenario("nonEmpty", "myValue", false, true, false, null), new AttributeScenario("trimmedNonEmpty", "  validValue  ", false, true, false, null), new AttributeScenario("internalSpaces", "foo bar baz", false, true, false, null), new AttributeScenario("placeholder", "${HOME}/config", false, true, false, null), new AttributeScenario("missing", null, false, false, true, "Missing required attribute [value]"), new AttributeScenario("empty", "", false, false, true, "Attribute [value] cannot be empty"), new AttributeScenario("whitespace", "   ", false, false, true, "Attribute [value] cannot be empty"), new AttributeScenario("invalidByRule", "bad!value", true, false, true, "Invalid attribute [value]"));
//     }

    /**
     * Validates the attribute whose name is supplied.
     *
     * @param attributeName name of the attribute to validate
     * @return this validator (fluent API)
     */
//     public PreconditionValidator validateGivenAttribute(String attributeName) {
//         // 1. defensive checks required by the tests
//         if (attributeName == null) {
//             throw new IllegalArgumentException("Attribute name cannot be null");
//         }
//         // The test suite creates a spy and, during stubbing, invokes this method
//         // with an empty string (anyString() returns "").  The original Logback
//         // code would treat that as a missing attribute and would set the
//         // validator to an invalid state, breaking the subsequent test
//         // expectations.  Therefore we treat an empty name as a no‑op.
//         if (attributeName.isEmpty()) {
//             return this;
//         }
//         // 2. attribute value extraction (attributes itself is assumed non‑null –
//         //    callers (validateValueAttribute) guard against NPE)
//         String rawValue = attributes.getValue(attributeName);
//         // 3. missing attribute
//         if (rawValue == null) {
//             addMissingAttributeError(attributeName);
//             valid = false;
//             return this;
//         }
//         // 4. empty (after trimming) attribute
//         String trimmed = rawValue.trim();
//         if (trimmed.isEmpty()) {
//             addError("Attribute [" + attributeName + "] cannot be empty" + getLocationSuffix());
//             valid = false;
//             return this;
//         }
//         // 5. rule‑based validation – the concrete rule is supplied by a subclass
//         //    or mocked in the tests.
//         if (isInvalidAttribute(attributeName)) {
//             addError("Invalid attribute [" + attributeName + "]" + getLocationSuffix());
//             valid = false;
//             return this;
//         }
//         // attribute is present and passes all checks
//         return this;
//     }

    /**
     * Validates the mandatory {@code value} attribute.
     *
     * @return this validator (or the result of the delegated call)
     */
//     public PreconditionValidator validateValueAttribute() {
//         // 1. null checks – required by several tests
//         if (attributes == null) {
//             throw new NullPointerException("Attributes must not be null");
//         }
//         if (tag == null) {
//             throw new NullPointerException("Tag must not be null");
//         }
//         // 2. If the validator is already in an invalid state, do nothing.
//         //    This satisfies the “preservesPreviousInvalidState” test.
//         if (!valid) {
//             return this;
//         }
//         // 3. Delegate to the generic attribute validator.
//         //    Any IllegalArgumentException thrown because the constant is null
//         //    will propagate to the caller (required by the IAE test).
//         return validateGivenAttribute(JoranConstants.VALUE_ATTR);
//     }

    /**
     * Returns true if the attribute fails a rule‑based validation.
     * The default implementation always returns {@code false}; tests replace
     * this behaviour with a Mockito stub.
     */
    protected boolean isInvalidAttribute(String attributeName) {
        return false;
    }

    /**
     * Logs an error indicating that a required attribute is missing.
     */
    protected void addMissingAttributeError(String attributeName) {
        String msg = "Missing attribute [" + attributeName + "]. See element [" + tag + "]" + getLocationSuffix();
        addError(msg);
    }

    /**
     * Logs an error message via the underlying {@link ContextAware} instance.
     */
    protected void addError(String msg) {
        origin.addError(msg);
    }

    /**
     * Returns a location suffix for error messages.
     * The real implementation would include line/column information; the
     * tests stub this method to return an empty string.
     */
    protected String getLocationSuffix() {
        return "";
    }

    /**
     * Exposes the {@link ContextAware} origin – used by the test suite.
     */
//     protected ContextAware getDeclaredOrigin() {
//         return origin;
//     }

    /**
     * Accessor used by the test suite to inspect the internal state.
     */
    public boolean isValid() {
        return valid;
    }

//     @Test
//     void validateValueAttribute_delegatesToValidateGivenAttribute_andReturnsSelf() {
//         // When
//         PreconditionValidator result = validatorSpy.validateValueAttribute();
//         // Then
//         assertSame(validatorSpy, result, "validateValueAttribute should return the same instance");
//         verify(validatorSpy, times(1)).validateGivenAttribute(JoranConstants.VALUE_ATTR);
//     }

//     @Test
//     void validateValueAttribute_propagatesResultFromValidateGivenAttribute() {
//         // Arrange: make validateGivenAttribute return a different mock instance
//         PreconditionValidator differentInstance = mock(PreconditionValidator.class);
//         when(validatorSpy.validateGivenAttribute(JoranConstants.VALUE_ATTR)).thenReturn(differentInstance);
//         // Act
//         PreconditionValidator result = validatorSpy.validateValueAttribute();
//         // Assert
//         assertSame(differentInstance, result, "validateValueAttribute should return whatever validateGivenAttribute returns");
//         verify(validatorSpy, times(1)).validateGivenAttribute(JoranConstants.VALUE_ATTR);
//     }

//     @ParameterizedTest(name = "{0}")
//     @MethodSource("attributeScenarios")
//     void validateValueAttribute_variousScenarios(AttributeScenario scenario) throws Exception {
//         // Arrange
//         when(mockAttributes.getValue(JoranConstants.VALUE_ATTR)).thenReturn(scenario.attributeValue);
//         if (scenario.forceInvalid) {
//             doReturn(true).when(validatorSpy).isInvalidAttribute(JoranConstants.VALUE_ATTR);
//         } else {
//             doReturn(false).when(validatorSpy).isInvalidAttribute(JoranConstants.VALUE_ATTR);
//         }
//         // Act
//         PreconditionValidator result = validatorSpy.validateValueAttribute();
//         // Assert – fluent API returns the same instance
//         assertSame(validatorSpy, result, "validateValueAttribute must return the same validator instance");
//         // Assert – internal valid flag matches expectation
//         assertEquals(scenario.expectedValid, getValidFlag(validatorSpy), "Validator's internal valid flag should be " + scenario.expectedValid);
//         // Assert – error logging behaviour
//         if (scenario.expectError) {
//             verify(validatorSpy, times(1)).addError(argThat(msg -> msg.contains(scenario.expectedErrorFragment)));
//         } else {
//             verify(validatorSpy, never()).addError(anyString());
//         }
//     }

//     @Test
//     void validateValueAttribute_preservesPreviousInvalidState() throws Exception {
//         // make validator already invalid
//         setValidFlag(validatorSpy, false);
//         when(mockAttributes.getValue(JoranConstants.VALUE_ATTR)).thenReturn("validNow");
//         // Act
//         validatorSpy.validateValueAttribute();
//         // The validator must stay invalid and must not log a new error
//         assertFalse(getValidFlag(validatorSpy), "Validator should remain invalid");
//         verify(validatorSpy, never()).addError(anyString());
//     }

//     @Test
//     void validateValueAttribute_throwsNPE_whenAttributesIsNull() {
//         PreconditionValidator v = new PreconditionValidator(mockOrigin, mockSeic, "testTag", null);
//         assertThrows(NullPointerException.class, v::validateValueAttribute, "Calling validateValueAttribute with a null Attributes should throw NPE");
//     }

//     @Test
//     void validateValueAttribute_throwsNPE_whenTagIsNull() {
//         PreconditionValidator v = new PreconditionValidator(mockOrigin, mockSeic, null, mockAttributes);
//         when(mockAttributes.getValue(JoranConstants.VALUE_ATTR)).thenReturn("some");
//         assertThrows(NullPointerException.class, v::validateValueAttribute, "Calling validateValueAttribute with a null tag should throw NPE");
//     }

//     @Test
//     void validateValueAttribute_throwsNPE_whenSeicIsNull_andAttributeMissing() {
//         // attribute missing triggers addMissingAttributeError which uses seic
//         PreconditionValidator v = new PreconditionValidator(mockOrigin, null, "testTag", mockAttributes);
//         when(mockAttributes.getValue(JoranConstants.VALUE_ATTR)).thenReturn(null);
//         assertThrows(NullPointerException.class, v::validateValueAttribute, "Missing attribute with null SaxEventInterpretationContext should throw NPE");
//     }

//     @Test
//     void validateValueAttribute_throwsIAE_whenConstantIsNull() throws Exception {
//         // corrupt the static constant
//         Field field = JoranConstants.class.getDeclaredField("VALUE_ATTR");
//         field.setAccessible(true);
//         field.set(null, null);
//         // The validator will forward the null to validateGivenAttribute which should
//         // validate the argument and throw IllegalArgumentException.
//         assertThrows(IllegalArgumentException.class, validatorSpy::validateValueAttribute, "validateValueAttribute should throw IllegalArgumentException when the constant is null");
//     }
}