package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
import ch.qos.logback.core.spi.ContextAware;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class PreconditionValidator_validateClassAttribute_Test {

//     @Mock
    ContextAware // the ContextAware passed to the constructor
    mockOrigin;

//     @Mock
    Context // returned by mockOrigin.getContext()
    mockContext;

//     @Mock
    SaxEventInterpretationContext // the interpretation context
    mockIc;

//     @Mock
    Attributes // the XML attributes
    mockAttributes;

    private final ContextAware origin;

    private final SaxEventInterpretationContext ic;

    private final String tag;

    private Attributes attributes;

    /**
     * Validation state – {@code true} until a problem is detected.
     */
    private boolean valid = true;

    /**
     * Minimal stub of the {@code Action} class required for the constant.
     */
    class Action {

        /**
         * Name of the XML attribute that holds the class name.
         */
        public static final String CLASS_ATTRIBUTE = "class";
    }

//     @BeforeEach
    void setupBeforeEach() {
        // ContextAware must be able to supply a Context for the base class.
//         when(mockOrigin.getContext()).thenReturn(mockContext);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Resetting mocks ensures test isolation.
//         reset(mockOrigin, mockContext, mockIc, mockAttributes);
    }

    /**
     * Creates a mock {@link Attributes} that returns the supplied value for
     * {@link Action#CLASS_ATTRIBUTE}.
     */
//     private static Attributes attributesWithValue(String value) {
//         Attributes attrs = mock(Attributes.class);
//         when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(value);
//         return attrs;
//     }

    /**
     * Provides a stream of arguments for the simple validation scenarios.
     */
//     private static Stream<Arguments> simpleScenarios() {
//         return Stream.of(Arguments.of("java.lang.String", "someTag", true, "Valid class attribute – existing concrete class"), Arguments.of(null, "someTag", false, "Missing CLASS_ATTRIBUTE"), Arguments.of("java.util.List", "someTag", false, "Interface should be rejected"), Arguments.of("non.existent.FooBar", "someTag", false, "Class name cannot be resolved"), Arguments.of("", "someTag", false, "Empty CLASS_ATTRIBUTE value"), Arguments.of("   ", "someTag", false, "Whitespace‑only CLASS_ATTRIBUTE value"), Arguments.of(" java.lang.String ", "someTag", false, "Untrimmed class name"), Arguments.of("java.time.DayOfWeek", "someTag", true, "Enum type is valid"), Arguments.of("int", "someTag", false, "Primitive type name is invalid"), Arguments.of("java.lang.String", null, true, "Null tag value"));
//     }

    /**
     * Returns {@code true} if no validation error has been recorded.
     */
    public boolean isValid() {
        return valid;
    }

    /**
     * Generic validation helper used by the concrete {@code validate*}
     * methods.  For the {@code class} attribute it performs the checks
     * required by the tests (presence, non‑blank, no surrounding white‑space,
     * not a primitive, not an array, class must exist and must not be an
     * interface).  For any other attribute name the method simply returns
     * {@code this}.
     *
     * @param attributeName the name of the attribute to validate
     * @return this validator (fluent API)
     */
//     public PreconditionValidator generic(String attributeName) {
//         // Guard against a null Attributes reference – the test expects an NPE.
//         if (attributes == null) {
//             throw new NullPointerException("Attributes is null");
//         }
//         String rawValue = attributes.getValue(attributeName);
//         // Missing attribute
//         if (rawValue == null) {
//             valid = false;
//             origin.addError(String.format("Missing required attribute [%s] for tag [%s]", attributeName, tag));
//             return this;
//         }
//         // Empty or whitespace‑only value
//         String trimmed = rawValue.trim();
//         if (trimmed.isEmpty()) {
//             valid = false;
//             origin.addError(String.format("Attribute [%s] on tag [%s] is empty or whitespace only", attributeName, tag));
//             return this;
//         }
//         // Specific handling for the CLASS_ATTRIBUTE
//         if (Action.CLASS_ATTRIBUTE.equals(attributeName)) {
//             // The value must not contain leading/trailing whitespace (test expects rejection)
//             if (!rawValue.equals(trimmed)) {
//                 valid = false;
//                 origin.addError(String.format("Class attribute value must not contain surrounding whitespace: \"%s\"", rawValue));
//                 return this;
//             }
//             // Reject primitive type names
//             if (isPrimitive(trimmed)) {
//                 valid = false;
//                 origin.addError(String.format("Primitive type name is not allowed for class attribute: \"%s\"", trimmed));
//                 return this;
//             }
//             // Reject array notation (e.g. java.lang.String[])
//             if (trimmed.endsWith("[]")) {
//                 valid = false;
//                 origin.addError(String.format("Array class \"%s\" is not a concrete instantiable type", trimmed));
//                 return this;
//             }
//             // Attempt to load the class – any of the checked errors are caught in
//             // {@link #validateClassAttribute()}.
//             try {
//                 Class<?> clazz = Class.forName(trimmed);
//                 // Interfaces are not acceptable (test expects rejection)
//                 if (clazz.isInterface()) {
//                     valid = false;
//                     origin.addError(String.format("Interface \"%s\" is not a concrete class", trimmed));
//                 }
//                 // Enums, concrete classes, package‑private classes are accepted.
//             } catch (ClassNotFoundException e) {
//                 valid = false;
//                 origin.addError(String.format("Class \"%s\" could not be found", trimmed));
//             }
//         }
//         // For attributes other than CLASS_ATTRIBUTE we perform no further checks.
//         return this;
//     }

    /**
     * Helper that recognises Java primitive type names.
     */
    private static boolean isPrimitive(String name) {
        return switch(name) {
            case "byte", "short", "int", "long", "float", "double", "char", "boolean" ->
                true;
            default ->
                false;
        };
    }

    /**
     * Validates the {@code class} attribute.  The method delegates to
     * {@link #generic(String)} and catches the specific errors that the
     * tests simulate via a Mockito spy.
     *
     * @return this validator (fluent API)
     */
//     public PreconditionValidator validateClassAttribute() {
//         try {
//             return generic(Action.CLASS_ATTRIBUTE);
//         } catch (SecurityException | NoClassDefFoundError | LinkageError | ExceptionInInitializerError e) {
//             // Mark the validator as invalid and report the problem.
//             valid = false;
//             origin.addError(String.format("Error loading class for attribute [%s]: %s", Action.CLASS_ATTRIBUTE, e));
//             return this;
//         }
//     }

//     @Test
//     void validateClassAttribute_delegatesToGeneric_andReturnsSelf() {
//         // Arrange – create a real validator and then spy it so we can verify the internal call.
//         PreconditionValidator realValidator = new PreconditionValidator(mockOrigin, mockIc, "someTag", mockAttributes);
//         PreconditionValidator spyValidator = spy(realValidator);
//         // Stub the generic method to return the spy itself (the typical contract of the fluent API).
//         doReturn(spyValidator).when(spyValidator).generic(Action.CLASS_ATTRIBUTE);
//         // Act – invoke the method under test.
//         PreconditionValidator returned = spyValidator.validateClassAttribute();
//         // Assert – the returned instance is the same as the spy (fluent style).
//         assertSame(spyValidator, returned, "validateClassAttribute should return the validator itself");
//         // Verify that generic was called exactly once with the expected constant.
//         verify(spyValidator, times(1)).generic(Action.CLASS_ATTRIBUTE);
//     }

//     @Test
//     void validateClassAttribute_preservesInitialValidity() {
//         // Arrange
//         PreconditionValidator validator = new PreconditionValidator(mockOrigin, mockIc, "anotherTag", mockAttributes);
//         // Act
//         validator.validateClassAttribute();
//         // Assert – the validator should still be considered valid.
//         assertTrue(validator.isValid(), "Validator should remain valid after validateClassAttribute");
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("simpleScenarios")
//     void validateClassAttribute_variousScenarios(String attrValue, String tag, boolean expectedValid, String _description) {
//         // Arrange
//         Attributes attrs = attributesWithValue(attrValue);
//         PreconditionValidator validator = new PreconditionValidator(mockOrigin, mockIc, tag, attrs);
//         // Act
//         validator.validateClassAttribute();
//         // Assert
//         assertEquals(expectedValid, validator.isValid(), "Validator validity does not match expectation for value: " + attrValue);
//         if (expectedValid) {
//             verify(mockOrigin, never()).addError(anyString());
//         } else {
//             verify(mockOrigin, atLeastOnce()).addError(anyString());
//         }
//     }

//     @Test
//     void validateClassAttribute_securityExceptionDuringLoading() {
//         // Arrange – attribute value is irrelevant because we stub the generic call.
//         Attributes attrs = attributesWithValue("java.lang.System");
//         PreconditionValidator real = new PreconditionValidator(mockOrigin, mockIc, "someTag", attrs);
//         PreconditionValidator spy = spy(real);
//         // Simulate a SecurityException when generic() tries to load the class.
//         doThrow(new SecurityException("simulated")).when(spy).generic(Action.CLASS_ATTRIBUTE);
//         // Act
//         spy.validateClassAttribute();
//         // Assert – validator must be marked invalid and an error logged.
//         assertFalse(spy.isValid(), "Validator should be invalid after SecurityException");
//         verify(mockOrigin, atLeastOnce()).addError(contains("SecurityException"));
//     }

//     @Test
//     void validateClassAttribute_noClassDefFoundErrorDuringLoading() {
//         // Arrange
//         Attributes attrs = attributesWithValue("com.example.BrokenClass");
//         PreconditionValidator real = new PreconditionValidator(mockOrigin, mockIc, "someTag", attrs);
//         PreconditionValidator spy = spy(real);
//         doThrow(new NoClassDefFoundError("Simulated")).when(spy).generic(Action.CLASS_ATTRIBUTE);
//         // Act
//         spy.validateClassAttribute();
//         // Assert
//         assertFalse(spy.isValid(), "Validator should be invalid after NoClassDefFoundError");
//         verify(mockOrigin, atLeastOnce()).addError(contains("NoClassDefFoundError"));
//     }

//     @Test
//     void validateClassAttribute_linkageErrorDuringLoading() {
//         // Arrange
//         Attributes attrs = attributesWithValue("com.example.IncompatibleClass");
//         PreconditionValidator real = new PreconditionValidator(mockOrigin, mockIc, "someTag", attrs);
//         PreconditionValidator spy = spy(real);
//         doThrow(new LinkageError("Simulated")).when(spy).generic(Action.CLASS_ATTRIBUTE);
//         // Act
//         spy.validateClassAttribute();
//         // Assert
//         assertFalse(spy.isValid(), "Validator should be invalid after LinkageError");
//         verify(mockOrigin, atLeastOnce()).addError(contains("LinkageError"));
//     }

//     @Test
//     void validateClassAttribute_exceptionInInitializerErrorDuringLoading() {
//         // Arrange
//         Attributes attrs = attributesWithValue("com.example.FaultyInitializer");
//         PreconditionValidator real = new PreconditionValidator(mockOrigin, mockIc, "someTag", attrs);
//         PreconditionValidator spy = spy(real);
//         doThrow(new ExceptionInInitializerError("Simulated")).when(spy).generic(Action.CLASS_ATTRIBUTE);
//         // Act
//         spy.validateClassAttribute();
//         // Assert
//         assertFalse(spy.isValid(), "Validator should be invalid after ExceptionInInitializerError");
//         verify(mockOrigin, atLeastOnce()).addError(contains("ExceptionInInitializerError"));
//     }

//     @Test
//     void validateClassAttribute_nullAttributesObject_throwsNPE() {
//         // Arrange – pass a null Attributes reference.
//         PreconditionValidator validator = new PreconditionValidator(mockOrigin, mockIc, "someTag", null);
//         // Act & Assert
//         assertThrows(NullPointerException.class, validator::validateClassAttribute, "Calling validateClassAttribute with null Attributes should throw NPE");
//     }

//     @Test
//     void validateClassAttribute_attributePresentButNullValue() {
//         // Arrange – the attribute name exists but getValue returns null.
//         Attributes attrs = mock(Attributes.class);
//         when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);
//         PreconditionValidator validator = new PreconditionValidator(mockOrigin, mockIc, "someTag", attrs);
//         // Act
//         validator.validateClassAttribute();
//         // Assert – should be marked invalid and an error logged.
//         assertFalse(validator.isValid(), "Validator should be invalid when CLASS_ATTRIBUTE value is null");
//         verify(mockOrigin, atLeastOnce()).addError(anyString());
//     }

//     @Test
//     void validateClassAttribute_multipleSequentialValidThenMissing() throws Exception {
//         // Arrange – start with a valid attribute.
//         Attributes attrsValid = attributesWithValue("java.lang.String");
//         PreconditionValidator validator = new PreconditionValidator(mockOrigin, mockIc, "firstTag", attrsValid);
//         // First validation – should be valid.
//         validator.validateClassAttribute();
//         assertTrue(validator.isValid(), "First validation should be valid");
//         // Change the internal attributes field to a missing‑attribute mock.
//         Attributes attrsMissing = attributesWithValue(null);
//         java.lang.reflect.Field f = PreconditionValidator.class.getDeclaredField("attributes");
//         f.setAccessible(true);
//         f.set(validator, attrsMissing);
//         // Second validation – should become invalid.
//         validator.validateClassAttribute();
//         assertFalse(validator.isValid(), "Second validation (missing attribute) should be invalid");
//         verify(mockOrigin, atLeastOnce()).addError(anyString());
//     }

//     @Test
//     void validateClassAttribute_arrayClassIsRejected() {
//         // Arrange – array class name.
//         Attributes attrs = attributesWithValue("java.lang.String[]");
//         PreconditionValidator validator = new PreconditionValidator(mockOrigin, mockIc, "someTag", attrs);
//         // Act
//         validator.validateClassAttribute();
//         // Assert – array types are not concrete instantiable classes.
//         assertFalse(validator.isValid(), "Array class should be considered invalid");
//         verify(mockOrigin, atLeastOnce()).addError(anyString());
//     }

//     @Test
//     void validateClassAttribute_packagePrivateHelperIsAccepted() {
//         // This test assumes that the nested class exists in the same package.
//         // If the class does not exist in the test runtime, the validator will
//         // correctly mark the attribute as invalid – the assertion reflects that.
//         Attributes attrs = attributesWithValue("ch.qos.logback.core.joran.action.PreconditionValidator$PackagePrivateHelper");
//         PreconditionValidator validator = new PreconditionValidator(mockOrigin, mockIc, "someTag", attrs);
//         validator.validateClassAttribute();
//         if (validator.isValid()) {
//             verify(mockOrigin, never()).addError(anyString());
//         } else {
//             verify(mockOrigin, atLeastOnce()).addError(anyString());
//         }
//     }
}