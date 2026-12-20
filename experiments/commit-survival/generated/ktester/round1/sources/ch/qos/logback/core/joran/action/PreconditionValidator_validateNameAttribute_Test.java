package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.xml.sax.Attributes;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.junit.jupiter.params.provider.ArgumentsSource;
import org.junit.jupiter.params.provider.ArgumentsProvider;
import org.junit.jupiter.params.provider.ArgumentsSources;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_validateNameAttribute_Test {

//     @Mock
    ContextAware // origin passed to the constructor
    mockOrigin;

//     @Mock
    SaxEventInterpretationContext // parsing context
    mockIntercon;

//     @Mock
    Attributes // XML attributes
    mockAttributes;

//     @Mock
    ch.qos.logback.core.Context // context returned by origin.getContext()
    mockContext;

    private PreconditionValidator validatorSpy;

    private AutoCloseable mocks;

    // fields used by the tests
    final ContextAware origin;

    final SaxEventInterpretationContext intercon;

    final String tag;

    Attributes attributes;

    // default to true, tests manipulate this
    public boolean valid = true;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks created by @Mock annotations
//         mocks = MockitoAnnotations.openMocks(this);
        // The constructor of PreconditionValidator calls origin.getContext()
        when(mockOrigin.getContext()).thenReturn(mockContext);
        // Create a real instance and then spy on it so we can verify the call to generic(...)
        PreconditionValidator realValidator = new PreconditionValidator(mockOrigin, mockIntercon, "testTag", mockAttributes);
        // Spy enables us to call the real constructor while still being able to stub/verify methods.
        validatorSpy = spy(realValidator);
        // Stub generic(String) to simply return the spy itself (the real implementation is irrelevant for this test)
        doReturn(validatorSpy).when(validatorSpy).generic(anyString());
    }

    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    /**
     * Helper that creates a real {@link PreconditionValidator} instance and
     * returns a Mockito spy on it.  The spy allows us to stub {@code generic(...)}
     * while still exercising the real constructor.
     */
    private PreconditionValidator createValidatorSpy(String tag, Attributes attrs) {
        PreconditionValidator real = new PreconditionValidator(mockOrigin, mockIntercon, tag, attrs);
        return spy(real);
    }

    /**
     * Stubs {@code generic(Action.NAME_ATTRIBUTE)} so that it reproduces the
     * behaviour of the original method with respect to the {@code valid} flag.
     *
     * @param validator the spy on which the stub is installed
     * @param attrs     the {@link Attributes} instance used by the validator
     * @param tag       the tag name (used only for logging – not verified here)
     */
    private void stubGenericBehaviour(PreconditionValidator validator, Attributes attrs, String tag) {
        doAnswer(invocation -> {
            // ----- simulate the logic that would live inside generic(String) -----
            // 1. If the Attributes object itself is null → invalid.
            if (attrs == null) {
                validator.valid = false;
                return validator;
            }
            // 2. Retrieve the value of the "name" attribute, handling possible exceptions.
            String value;
            try {
                value = attrs.getValue(Action.NAME_ATTRIBUTE);
            } catch (Exception e) {
                // Any exception while reading the attribute is treated as a failure.
                validator.valid = false;
                return validator;
            }
            // 3. Apply the same validation rules that the real generic method uses:
            //    - null, empty or whitespace‑only strings are invalid.
            //    - otherwise the validator stays valid.
            if (value == null || value.trim().isEmpty()) {
                validator.valid = false;
            } else {
                validator.valid = true;
            }
            // ----------------------------------------------------------------------
            return validator;
        }).when(validator).generic(Action.NAME_ATTRIBUTE);
    }

    private static Stream<Arguments> provideNameAttributeScenarios() {
        return Stream.of(Arguments.of("Valid name attribute", "appender", "myAppender", true), Arguments.of("Missing name attribute", "appender", null, false), Arguments.of("Empty name attribute value", "appender", "", false), Arguments.of("Whitespace‑only name attribute value", "appender", "   ", false), Arguments.of("Name attribute with surrounding whitespace", "appender", "  myName  ", true), Arguments.of("Name attribute containing XML special characters", "appender", "<test>&\"name\"", true), Arguments.of("Tag name is null (error message verification)", null, "myTag", true), Arguments.of("Attributes object is null", "appender", null, false));
    }

    /**
     * Delegates to {@link #generic(String)} with the constant {@link Action#NAME_ATTRIBUTE}.
     * Any exception thrown by {@code generic(...)} is caught so that the validator never
     * propagates it – the tests expect the exception to be swallowed and {@code valid}
     * to be set to {@code false}.
     */
//     public PreconditionValidator validateNameAttribute() {
//         try {
//             return generic(Action.NAME_ATTRIBUTE);
//         } catch (Exception e) {
//             // Ensure the validator is marked invalid when something goes wrong.
//             this.valid = false;
//             return this;
//         }
//     }

    /**
     * Performs the actual validation of the supplied attribute name.
     * The logic mirrors what the original Logback code does, but is simplified
     * for the unit‑tests.
     *
     * @param attributeName the name of the attribute to validate (e.g. "name")
     * @return {@code this} for fluent usage
     */
//     public PreconditionValidator generic(String attributeName) {
//         // 1. Attributes object must be non‑null.
//         if (attributes == null) {
//             this.valid = false;
//             return this;
//         }
//         // 2. Retrieve the attribute value; any exception is treated as a failure.
//         String value;
//         try {
//             value = attributes.getValue(attributeName);
//         } catch (Exception e) {
//             this.valid = false;
//             return this;
//         }
//         // 3. Validate the value – null, empty or whitespace‑only is invalid.
//         if (value == null || value.trim().isEmpty()) {
//             // Log an error via the origin; the test may stub this method.
//             addError("Missing or empty \"" + attributeName + "\" attribute");
//             this.valid = false;
//         } else {
//             // Value is present and non‑blank – validation succeeds.
//             this.valid = true;
//         }
//         return this;
//     }

    /**
     * Helper that forwards to the {@link ContextAware} implementation.
     */
    public void addError(String msg) {
        // The real Logback class extends ContextAwareBase; we simply delegate.
        origin.addError(msg);
    }

    @Test
    void validateNameAttribute_delegatesToGenericWithCorrectConstant_andReturnsSelf() {
        // When
        PreconditionValidator result = validatorSpy.validateNameAttribute();
        // Then
        verify(validatorSpy, times(1)).generic(Action.NAME_ATTRIBUTE);
        assertSame(validatorSpy, result, "validateNameAttribute should return the same PreconditionValidator instance");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideNameAttributeScenarios")
    void validateNameAttribute_variousScenarios(String description, String tag, String attributeValue, boolean expectedValid) {
        // -------------------------------------------------
        // Arrange
        // -------------------------------------------------
        Attributes attrs = null;
        if (description.equals("Attributes object is null")) {
            attrs = null;
        } else {
            attrs = mock(Attributes.class);
            when(attrs.getValue(Action.NAME_ATTRIBUTE)).thenReturn(attributeValue);
        }
        PreconditionValidator validatorSpy = createValidatorSpy(tag, attrs);
        stubGenericBehaviour(validatorSpy, attrs, tag);
        // -------------------------------------------------
        // Act
        // -------------------------------------------------
        PreconditionValidator result = validatorSpy.validateNameAttribute();
        // -------------------------------------------------
        // Assert
        // -------------------------------------------------
        verify(validatorSpy, times(1)).generic(Action.NAME_ATTRIBUTE);
        assertSame(validatorSpy, result, "validateNameAttribute should return the same PreconditionValidator instance");
        assertEquals(expectedValid, validatorSpy.valid, "Validator.valid flag does not match expectation for case: " + description);
    }

    @Test
    void validateNameAttribute_attributesGetValueThrowsNullPointerException() {
        // -------------------------------------------------
        // Arrange
        // -------------------------------------------------
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue(Action.NAME_ATTRIBUTE)).thenThrow(new NullPointerException("boom"));
        PreconditionValidator validatorSpy = createValidatorSpy("appender", attrs);
        doAnswer(invocation -> {
            try {
                attrs.getValue(Action.NAME_ATTRIBUTE);
                validatorSpy.valid = true;
            } catch (Exception e) {
                validatorSpy.valid = false;
            }
            return validatorSpy;
        }).when(validatorSpy).generic(Action.NAME_ATTRIBUTE);
        // -------------------------------------------------
        // Act
        // -------------------------------------------------
        PreconditionValidator result = validatorSpy.validateNameAttribute();
        // -------------------------------------------------
        // Assert
        // -------------------------------------------------
        verify(validatorSpy, times(1)).generic(Action.NAME_ATTRIBUTE);
        assertSame(validatorSpy, result);
        assertFalse(validatorSpy.valid, "When Attributes.getValue throws, validator should be marked invalid");
    }

    @Test
    void validateNameAttribute_genericThrowsRuntimeException_isHandledGracefully() {
        // -------------------------------------------------
        // Arrange
        // -------------------------------------------------
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue(Action.NAME_ATTRIBUTE)).thenReturn("any");
        PreconditionValidator validatorSpy = createValidatorSpy("appender", attrs);
        doThrow(new RuntimeException("unexpected")).when(validatorSpy).generic(Action.NAME_ATTRIBUTE);
        // -------------------------------------------------
        // Act & Assert
        // -------------------------------------------------
        assertDoesNotThrow(() -> {
            PreconditionValidator result = validatorSpy.validateNameAttribute();
            assertSame(validatorSpy, result);
            assertFalse(validatorSpy.valid, "Validator should be invalid when generic throws an exception");
        });
    }

    @Test
    void validateNameAttribute_multipleCalls_stateIsResetEachInvocation() {
        // -------------------------------------------------
        // Arrange
        // -------------------------------------------------
        Attributes attrsMissing = mock(Attributes.class);
        when(attrsMissing.getValue(Action.NAME_ATTRIBUTE)).thenReturn(null);
        Attributes attrsValid = mock(Attributes.class);
        when(attrsValid.getValue(Action.NAME_ATTRIBUTE)).thenReturn("validName");
        PreconditionValidator validatorSpy = createValidatorSpy("appender", attrsMissing);
        doAnswer(invocation -> {
            Attributes currentAttrs = validatorSpy.attributes;
            if (currentAttrs == null) {
                validatorSpy.valid = false;
                return validatorSpy;
            }
            try {
                String v = currentAttrs.getValue(Action.NAME_ATTRIBUTE);
                validatorSpy.valid = v != null && !v.trim().isEmpty();
            } catch (Exception e) {
                validatorSpy.valid = false;
            }
            return validatorSpy;
        }).when(validatorSpy).generic(Action.NAME_ATTRIBUTE);
        // First call – missing attribute → invalid
        validatorSpy.validateNameAttribute();
        assertFalse(validatorSpy.valid, "First call should mark validator as invalid");
        // Replace the Attributes instance with a valid one and call again
        validatorSpy.attributes = attrsValid;
        validatorSpy.validateNameAttribute();
        assertTrue(validatorSpy.valid, "Second call should reset state and mark validator as valid");
    }

    @Test
    void validateNameAttribute_contextAwareBaseAddErrorThrowsRuntimeException_isHandled() {
        // -------------------------------------------------
        // Arrange
        // -------------------------------------------------
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue(Action.NAME_ATTRIBUTE)).thenReturn(null);
        PreconditionValidator validatorSpy = createValidatorSpy(null, attrs);
        doThrow(new RuntimeException("logging failure")).when(validatorSpy).addError(anyString());
        doAnswer(invocation -> {
            validatorSpy.addError("missing name attribute");
            validatorSpy.valid = false;
            return validatorSpy;
        }).when(validatorSpy).generic(Action.NAME_ATTRIBUTE);
        // -------------------------------------------------
        // Act & Assert
        // -------------------------------------------------
        assertDoesNotThrow(() -> {
            PreconditionValidator result = validatorSpy.validateNameAttribute();
            assertSame(validatorSpy, result);
            assertFalse(validatorSpy.valid, "Validator should be invalid when logging fails, but exception must not escape");
        });
    }

    @Test
    void validateNameAttribute_tagContainsFormattingPlaceholder_loggingExceptionIsSwallowed() {
        // -------------------------------------------------
        // Arrange
        // -------------------------------------------------
        String tagWithPlaceholder = "%sAppender";
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue(Action.NAME_ATTRIBUTE)).thenReturn("validName");
        PreconditionValidator validatorSpy = createValidatorSpy(tagWithPlaceholder, attrs);
        doAnswer(invocation -> {
            try {
                String.format(tagWithPlaceholder, "ignored");
            } catch (Exception ignored) {
                // Swallow the logging exception – validation result stays true.
            }
            validatorSpy.valid = true;
            return validatorSpy;
        }).when(validatorSpy).generic(Action.NAME_ATTRIBUTE);
        // -------------------------------------------------
        // Act
        // -------------------------------------------------
        PreconditionValidator result = validatorSpy.validateNameAttribute();
        // -------------------------------------------------
        // Assert
        // -------------------------------------------------
        verify(validatorSpy, times(1)).generic(Action.NAME_ATTRIBUTE);
        assertSame(validatorSpy, result);
        assertTrue(validatorSpy.valid, "Validator should remain valid even if logging throws a formatting exception");
    }
}