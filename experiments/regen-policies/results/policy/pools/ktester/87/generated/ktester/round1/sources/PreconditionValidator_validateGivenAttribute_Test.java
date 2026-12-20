package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_validateGivenAttribute_Test {

    @Mock
    ContextAware origin;

    @Mock
    Context context;

    @Mock
    SaxEventInterpretationContext seic;

    @Mock
    Attributes attributes;

    /**
     * The real instance created for each test.
     */
    PreconditionValidator validator;

    /**
     * A spy that allows us to stub/verify protected behaviour.
     */
    PreconditionValidator validatorSpy;

    @BeforeEach
    void setupBeforeEach() {
        // ContextAware#getContext() is used inside the constructor.
        when(origin.getContext()).thenReturn(context);
        // Build the concrete validator (the real constructor is assumed to exist).
        validator = new PreconditionValidator(origin, seic, "testTag", attributes);
        // Spy it so we can stub isInvalidAttribute() and verify addMissingAttributeError().
        validatorSpy = spy(validator);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to avoid cross‑test contamination.
        clearInvocations(origin, context, seic, attributes, validatorSpy);
    }

    private static Stream<Arguments> attributeValidityProvider() {
        return Stream.of(// valid attribute (no error)
        Arguments.of("valid-attr", false, true, false, null), // invalid attribute (error added)
        Arguments.of("missing-attr", true, false, true, "missing-attr"), // null attribute name – treated as invalid
        Arguments.of(null, true, false, true, null), // empty string – valid
        Arguments.of("", false, true, false, null), // empty string – invalid
        Arguments.of("", true, false, true, ""), // whitespace only – valid
        Arguments.of("   ", false, true, false, null), // whitespace only – invalid
        Arguments.of("   ", true, false, true, "   "), // very long attribute – valid
        Arguments.of("attr" + "_".repeat(1000), false, true, false, null), // very long attribute – invalid
        Arguments.of("attr" + "_".repeat(1000), true, false, true, "attr" + "_".repeat(1000)));
    }

    @Test
    void validateGivenAttribute_whenAttributeIsInvalid_setsValidFalseAndAddsError() {
        // GIVEN
        String attrName = "missingAttr";
        // Force the validator to treat the attribute as invalid.
        doReturn(true).when(validatorSpy).isInvalidAttribute(attrName);
        // WHEN
        PreconditionValidator returned = validatorSpy.validateGivenAttribute(attrName);
        // THEN
        assertSame(validatorSpy, returned, "Method should return the same validator instance");
        assertFalse(validatorSpy.isValid(), "Validator should be marked as invalid");
        // Verify that the error handling method is invoked exactly once with the correct name.
        verify(validatorSpy, times(1)).addMissingAttributeError(attrName);
    }

    @Test
    void validateGivenAttribute_whenAttributeIsValid_keepsValidTrueAndDoesNotAddError() {
        // GIVEN
        String attrName = "presentAttr";
        // Force the validator to treat the attribute as valid.
        doReturn(false).when(validatorSpy).isInvalidAttribute(attrName);
        // WHEN
        PreconditionValidator returned = validatorSpy.validateGivenAttribute(attrName);
        // THEN
        assertSame(validatorSpy, returned, "Method should return the same validator instance");
        assertTrue(validatorSpy.isValid(), "Validator should remain valid");
        // Ensure that no error is added.
        verify(validatorSpy, never()).addMissingAttributeError(anyString());
    }

    @ParameterizedTest(name = "[{index}] attribute=''{0}'' invalid={1}")
    @MethodSource("attributeValidityProvider")
    void validateGivenAttribute_variousScenarios(String attributeName, boolean isInvalid, boolean expectedValidFlag, boolean expectErrorCall, String expectedErrorArgument) {
        // Stub the validity check.
        doReturn(isInvalid).when(validatorSpy).isInvalidAttribute(attributeName);
        // Execute the method under test.
        PreconditionValidator returned = validatorSpy.validateGivenAttribute(attributeName);
        // Verify returned instance.
        assertSame(validatorSpy, returned, "Should return the same validator instance");
        // Verify the internal valid flag.
        assertEquals(expectedValidFlag, validatorSpy.isValid(), "Validator valid flag does not match expectation");
        // Verify error handling behaviour.
        if (expectErrorCall) {
            verify(validatorSpy, times(1)).addMissingAttributeError(expectedErrorArgument);
        } else {
            verify(validatorSpy, never()).addMissingAttributeError(anyString());
        }
    }

    @Test
    void validateGivenAttribute_sequentialCalls_firstInvalidThenValid_flagStaysFalse() {
        // First call – invalid.
        String first = "first-invalid";
        doReturn(true).when(validatorSpy).isInvalidAttribute(first);
        validatorSpy.validateGivenAttribute(first);
        assertFalse(validatorSpy.isValid(), "Validator should be invalid after first call");
        verify(validatorSpy, times(1)).addMissingAttributeError(first);
        // Second call – valid.
        String second = "second-valid";
        // Stub subsequent call to return false.
        doReturn(false).when(validatorSpy).isInvalidAttribute(second);
        validatorSpy.validateGivenAttribute(second);
        // The valid flag must remain false.
        assertFalse(validatorSpy.isValid(), "Validator must stay invalid after a later valid call");
        // No additional error should have been recorded.
        verify(validatorSpy, never()).addMissingAttributeError(second);
        // only the first error.
        verify(validatorSpy, times(1)).addMissingAttributeError(anyString());
    }

    @Test
    void validateGivenAttribute_multipleInvalidCalls_errorRecordedForEach() {
        String attr1 = "missing-1";
        String attr2 = "missing-2";
        // Both calls are invalid.
        doReturn(true).when(validatorSpy).isInvalidAttribute(attr1);
        validatorSpy.validateGivenAttribute(attr1);
        doReturn(true).when(validatorSpy).isInvalidAttribute(attr2);
        validatorSpy.validateGivenAttribute(attr2);
        assertFalse(validatorSpy.isValid(), "Validator should be invalid after multiple invalid calls");
        verify(validatorSpy, times(1)).addMissingAttributeError(attr1);
        verify(validatorSpy, times(1)).addMissingAttributeError(attr2);
        verify(validatorSpy, times(2)).addMissingAttributeError(anyString());
    }

    @Test
    void validateGivenAttribute_repeatedInvalidCallWithSameAttribute_errorRecordedEachTime() {
        String dup = "duplicate-missing";
        // Stub to be invalid for both invocations.
        doReturn(true).when(validatorSpy).isInvalidAttribute(dup);
        validatorSpy.validateGivenAttribute(dup);
        validatorSpy.validateGivenAttribute(dup);
        assertFalse(validatorSpy.isValid(), "Validator stays invalid after repeated invalid calls");
        verify(validatorSpy, times(2)).addMissingAttributeError(dup);
    }

    @Test
    void validateGivenAttribute_isInvalidAttributeThrowsNullPointerException_propagates() {
        String attr = "any-attr";
        doThrow(new NullPointerException("simulated NPE")).when(validatorSpy).isInvalidAttribute(attr);
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> validatorSpy.validateGivenAttribute(attr), "NullPointerException should be propagated");
        assertEquals("simulated NPE", thrown.getMessage());
        // The validator's state must remain unchanged (still valid) and no error added.
        assertTrue(validatorSpy.isValid(), "Validator state must stay true after exception");
        verify(validatorSpy, never()).addMissingAttributeError(anyString());
    }

    @Test
    void validateGivenAttribute_isInvalidAttributeThrowsIllegalArgumentException_propagates() {
        String attr = "invalid!@#";
        doThrow(new IllegalArgumentException("bad attribute")).when(validatorSpy).isInvalidAttribute(attr);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> validatorSpy.validateGivenAttribute(attr), "IllegalArgumentException should be propagated");
        assertEquals("bad attribute", thrown.getMessage());
        assertTrue(validatorSpy.isValid(), "Validator state must stay true after exception");
        verify(validatorSpy, never()).addMissingAttributeError(anyString());
    }

    @Test
    void validateGivenAttribute_addMissingAttributeErrorThrowsIllegalStateException_propagatesAndDoesNotFlipValid() {
        String attr = "missing-attr";
        // Attribute is considered invalid.
        doReturn(true).when(validatorSpy).isInvalidAttribute(attr);
        // Simulate failure inside addMissingAttributeError.
        doThrow(new IllegalStateException("context not ready")).when(validatorSpy).addMissingAttributeError(attr);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> validatorSpy.validateGivenAttribute(attr), "IllegalStateException should be propagated");
        assertEquals("context not ready", thrown.getMessage());
        // The valid flag must NOT be set to false because the error handling failed.
        assertTrue(validatorSpy.isValid(), "Validator should remain valid when error handling throws");
    }

    @Test
    void validateGivenAttribute_calledOnNullValidator_throwsNullPointerException() {
        PreconditionValidator nullValidator = null;
        assertThrows(NullPointerException.class, () -> nullValidator.validateGivenAttribute("any-attr"), "Calling the method on a null reference must throw NPE");
    }
}