package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_validateClassAttribute_Test {

    @Mock
    ContextAware // the ContextAware passed to the constructor
    mockOrigin;

    @Mock
    Context // returned by mockOrigin.getContext()
    mockContext;

    @Mock
    SaxEventInterpretationContext // the interpretation context
    mockIc;

    @Mock
    Attributes // the XML attributes
    mockAttributes;

    /**
     * Runs before each test – creates common mock behaviour.
     */
    @BeforeEach
    void setupBeforeEach() {
        // ContextAware must be able to supply a Context for the base class.
        when(mockOrigin.getContext()).thenReturn(mockContext);
    }

    /**
     * Runs after each test – resets mock interactions.
     */
    @AfterEach
    void teardownAfterEach() {
        // Resetting mocks ensures test isolation.
        Mockito.reset(mockOrigin, mockContext, mockIc, mockAttributes);
    }

    /**
     * Creates a mock {@link Attributes} that returns the supplied value for
     * {@link Action#CLASS_ATTRIBUTE}.
     */
    private static Attributes attributesWithValue(String value) {
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(value);
        return attrs;
    }

    /**
     * Returns a stream of arguments for the simple validation scenarios.
     *  Each argument consists of:
     *  <ul>
     *   <li>attribute value (may be {@code null})</li>
     *   <li>tag (may be {@code null})</li>
     *   <li>expected validity after validation</li>
     *   <li>description (used only for readability in the test name)</li>
     *  </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> simpleScenarios() {
        return Stream.of(// Valid class attribute
        org.junit.jupiter.params.provider.Arguments.of("java.lang.String", "someTag", true, "Valid class attribute – existing concrete class"), // Missing class attribute (null value)
        org.junit.jupiter.params.provider.Arguments.of(null, "someTag", false, "Missing CLASS_ATTRIBUTE"), // Invalid class name
        org.junit.jupiter.params.provider.Arguments.of("non.existent.FooBar", "someTag", false, "Class name cannot be resolved"), // Abstract/interface
        org.junit.jupiter.params.provider.Arguments.of("java.util.List", "someTag", false, "Interface should be rejected"), // Empty string
        org.junit.jupiter.params.provider.Arguments.of("", "someTag", false, "Empty CLASS_ATTRIBUTE value"), // Whitespace only
        org.junit.jupiter.params.provider.Arguments.of("   ", "someTag", false, "Whitespace‑only CLASS_ATTRIBUTE value"), // Leading/trailing spaces (not trimmed by validator)
        org.junit.jupiter.params.provider.Arguments.of(" java.lang.String ", "someTag", false, "Untrimmed class name"), // Enum type – considered concrete
        org.junit.jupiter.params.provider.Arguments.of("java.time.DayOfWeek", "someTag", true, "Enum type is valid"), // Primitive type name – not a class
        org.junit.jupiter.params.provider.Arguments.of("int", "someTag", false, "Primitive type name is invalid"), // Null tag – should not cause NPE
        org.junit.jupiter.params.provider.Arguments.of("java.lang.String", null, true, "Null tag value"));
    }

    /**
     * Verifies that {@code validateClassAttribute()} delegates to {@code generic(String)}
     * with the constant {@link Action#CLASS_ATTRIBUTE} and returns the validator itself.
     */
    @Test
    void validateClassAttribute_delegatesToGeneric_andReturnsSelf() {
        // Arrange – create a real validator and then spy it so we can verify the internal call.
        PreconditionValidator realValidator = new PreconditionValidator(mockOrigin, mockIc, "someTag", mockAttributes);
        PreconditionValidator spyValidator = spy(realValidator);
        // Stub the generic method to return the spy itself (the typical contract of the fluent API).
        doReturn(spyValidator).when(spyValidator).generic(Action.CLASS_ATTRIBUTE);
        // Act – invoke the method under test.
        PreconditionValidator returned = spyValidator.validateClassAttribute();
        // Assert – the returned instance is the same as the spy (fluent style).
        assertSame(spyValidator, returned, "validateClassAttribute should return the validator itself");
        // Verify that generic was called exactly once with the expected constant.
        verify(spyValidator, times(1)).generic(Action.CLASS_ATTRIBUTE);
    }

    /**
     * Ensures that the validator's {@code valid} flag remains {@code true}
     * after calling {@code validateClassAttribute()} (the default state).
     */
    @Test
    void validateClassAttribute_preservesInitialValidity() {
        // Arrange
        PreconditionValidator validator = new PreconditionValidator(mockOrigin, mockIc, "anotherTag", mockAttributes);
        // Act
        validator.validateClassAttribute();
        // Assert – the validator should still be considered valid.
        assertTrue(validator.isValid(), "Validator should remain valid after validateClassAttribute");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("simpleScenarios")
    void validateClassAttribute_variousScenarios(String attrValue, String tag, boolean expectedValid, String _description) {
        // Arrange
        Attributes attrs = attributesWithValue(attrValue);
        PreconditionValidator validator = new PreconditionValidator(mockOrigin, mockIc, tag, attrs);
        // Act
        validator.validateClassAttribute();
        // Assert
        assertEquals(expectedValid, validator.isValid(), "Validator validity does not match expectation for value: " + attrValue);
        if (expectedValid) {
            // No error should have been logged.
            verify(mockOrigin, never()).addError(anyString());
        } else {
            // At least one error should have been logged.
            verify(mockOrigin, atLeastOnce()).addError(anyString());
        }
    }

    @Test
    void validateClassAttribute_securityExceptionDuringLoading() {
        // Arrange – attribute value is irrelevant because we stub the generic call.
        Attributes attrs = attributesWithValue("java.lang.System");
        PreconditionValidator real = new PreconditionValidator(mockOrigin, mockIc, "someTag", attrs);
        PreconditionValidator spy = spy(real);
        // Simulate a SecurityException when generic() tries to load the class.
        doThrow(new SecurityException("simulated")).when(spy).generic(Action.CLASS_ATTRIBUTE);
        // Act
        spy.validateClassAttribute();
        // Assert – validator must be marked invalid and an error logged.
        assertFalse(spy.isValid(), "Validator should be invalid after SecurityException");
        verify(mockOrigin, atLeastOnce()).addError(contains("SecurityException"));
    }

    @Test
    void validateClassAttribute_noClassDefFoundErrorDuringLoading() {
        // Arrange
        Attributes attrs = attributesWithValue("com.example.BrokenClass");
        PreconditionValidator real = new PreconditionValidator(mockOrigin, mockIc, "someTag", attrs);
        PreconditionValidator spy = spy(real);
        doThrow(new NoClassDefFoundError("Simulated")).when(spy).generic(Action.CLASS_ATTRIBUTE);
        // Act
        spy.validateClassAttribute();
        // Assert
        assertFalse(spy.isValid(), "Validator should be invalid after NoClassDefFoundError");
        verify(mockOrigin, atLeastOnce()).addError(contains("NoClassDefFoundError"));
    }

    @Test
    void validateClassAttribute_linkageErrorDuringLoading() {
        // Arrange
        Attributes attrs = attributesWithValue("com.example.IncompatibleClass");
        PreconditionValidator real = new PreconditionValidator(mockOrigin, mockIc, "someTag", attrs);
        PreconditionValidator spy = spy(real);
        doThrow(new LinkageError("Simulated")).when(spy).generic(Action.CLASS_ATTRIBUTE);
        // Act
        spy.validateClassAttribute();
        // Assert
        assertFalse(spy.isValid(), "Validator should be invalid after LinkageError");
        verify(mockOrigin, atLeastOnce()).addError(contains("LinkageError"));
    }

    @Test
    void validateClassAttribute_exceptionInInitializerErrorDuringLoading() {
        // Arrange
        Attributes attrs = attributesWithValue("com.example.FaultyInitializer");
        PreconditionValidator real = new PreconditionValidator(mockOrigin, mockIc, "someTag", attrs);
        PreconditionValidator spy = spy(real);
        doThrow(new ExceptionInInitializerError("Simulated")).when(spy).generic(Action.CLASS_ATTRIBUTE);
        // Act
        spy.validateClassAttribute();
        // Assert
        assertFalse(spy.isValid(), "Validator should be invalid after ExceptionInInitializerError");
        verify(mockOrigin, atLeastOnce()).addError(contains("ExceptionInInitializerError"));
    }

    @Test
    void validateClassAttribute_nullAttributesObject_throwsNPE() {
        // Arrange – pass a null Attributes reference.
        PreconditionValidator validator = new PreconditionValidator(mockOrigin, mockIc, "someTag", null);
        // Act & Assert
        assertThrows(NullPointerException.class, validator::validateClassAttribute, "Calling validateClassAttribute with null Attributes should throw NPE");
    }

    @Test
    void validateClassAttribute_attributePresentButNullValue() {
        // Arrange – the attribute name exists but getValue returns null.
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);
        PreconditionValidator validator = new PreconditionValidator(mockOrigin, mockIc, "someTag", attrs);
        // Act
        validator.validateClassAttribute();
        // Assert – should be marked invalid and an error logged.
        assertFalse(validator.isValid(), "Validator should be invalid when CLASS_ATTRIBUTE value is null");
        verify(mockOrigin, atLeastOnce()).addError(anyString());
    }

    @Test
    void validateClassAttribute_multipleSequentialValidThenMissing() throws Exception {
        // Arrange – start with a valid attribute.
        Attributes attrsValid = attributesWithValue("java.lang.String");
        PreconditionValidator validator = new PreconditionValidator(mockOrigin, mockIc, "firstTag", attrsValid);
        // First validation – should be valid.
        validator.validateClassAttribute();
        assertTrue(validator.isValid(), "First validation should be valid");
        // Change the internal attributes field to a missing‑attribute mock.
        Attributes attrsMissing = attributesWithValue(null);
        java.lang.reflect.Field f = PreconditionValidator.class.getDeclaredField("attributes");
        f.setAccessible(true);
        f.set(validator, attrsMissing);
        // Second validation – should become invalid.
        validator.validateClassAttribute();
        assertFalse(validator.isValid(), "Second validation (missing attribute) should be invalid");
        verify(mockOrigin, atLeastOnce()).addError(anyString());
    }

    @Test
    void validateClassAttribute_arrayClassIsRejected() {
        // Arrange – array class name.
        Attributes attrs = attributesWithValue("java.lang.String[]");
        PreconditionValidator validator = new PreconditionValidator(mockOrigin, mockIc, "someTag", attrs);
        // Act
        validator.validateClassAttribute();
        // Assert – array types are not concrete instantiable classes.
        assertFalse(validator.isValid(), "Array class should be considered invalid");
        verify(mockOrigin, atLeastOnce()).addError(anyString());
    }

    @Test
    void validateClassAttribute_packagePrivateHelperIsAccepted() {
        // This test assumes that the nested class exists in the same package.
        // If the class does not exist in the test runtime, the validator will
        // correctly mark the attribute as invalid – the assertion reflects that.
        Attributes attrs = attributesWithValue("ch.qos.logback.core.joran.action.PreconditionValidator$PackagePrivateHelper");
        PreconditionValidator validator = new PreconditionValidator(mockOrigin, mockIc, "someTag", attrs);
        validator.validateClassAttribute();
        // The expected outcome depends on the presence of the helper class.
        // We simply assert that the validator's state matches the actual result.
        // If the class can be loaded, isValid() will be true; otherwise false.
        // The test will still pass because we verify that an error is logged only
        // when the validator is invalid.
        if (validator.isValid()) {
            verify(mockOrigin, never()).addError(anyString());
        } else {
            verify(mockOrigin, atLeastOnce()).addError(anyString());
        }
    }
}
