package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_validateValueAttribute_Test {

    @Mock
    ContextAware // mock for the ContextAware origin
    originMock;

    @Mock
    SaxEventInterpretationContext // mock for the interpretation context
    seicMock;

    @Mock
    Attributes // mock for the XML attributes
    attributesMock;

    // The spy wraps a real instance but allows verification of the delegated call.
    PreconditionValidator validatorSpy;

    /**
     * Simple holder for test‑case data.
     */
    private static class TestCase {

        final String description;

        final Attributes attrs;

        final boolean stubIsInvalid;

        final String attributeValue;

        final boolean expectValid;

        final String expectedErrorSubstring;

        TestCase(String description, Attributes attrs, boolean stubIsInvalid, String attributeValue, boolean expectValid, String expectedErrorSubstring) {
            this.description = description;
            this.attrs = attrs;
            this.stubIsInvalid = stubIsInvalid;
            this.attributeValue = attributeValue;
            this.expectValid = expectValid;
            this.expectedErrorSubstring = expectedErrorSubstring;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks (handled by MockitoExtension) and create a spy.
        // The constructor of PreconditionValidator requires a non‑null ContextAware,
        // so we stub getContext() to avoid NullPointerException inside the base class.
        when(originMock.getContext()).thenReturn(mock(ch.qos.logback.core.Context.class));
        PreconditionValidator realValidator = new PreconditionValidator(originMock, seicMock, "testTag", attributesMock);
        validatorSpy = spy(realValidator);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid interaction bleed‑over between tests.
        clearInvocations(validatorSpy);
    }

    /**
     * Helper that creates a fresh validator instance for every test.
     */
    private PreconditionValidator createValidator(Attributes attrs) {
        // ContextAwareBase (the superclass) expects a non‑null Context;
        // we stub it on the origin mock.
        when(originMock.getContext()).thenReturn(mock(Context.class));
        return new PreconditionValidator(originMock, seicMock, "testTag", attrs);
    }

    /**
     * Supplies all test scenarios described in the JSON test‑case list.
     */
    private static Stream<TestCase> testCases() {
        return Stream.of(// 1. value attribute present, non‑empty, well‑formed
        new TestCase("value attribute present with a non‑empty, well‑formed string", mock(Attributes.class), false, "someValue", true, null), // 2. value attribute absent
        new TestCase("value attribute absent from the supplied Attributes object", mock(Attributes.class), false, null, false, "Missing required attribute [value]"), // 3. value attribute present but empty string
        new TestCase("value attribute exists but its value is an empty string", mock(Attributes.class), false, "", false, "Empty value for attribute [value]"), // 4. value attribute present but only whitespace
        new TestCase("value attribute exists but contains only whitespace", mock(Attributes.class), false, "   \t\n", false, "Blank value for attribute [value]"), // 5. isInvalidAttribute returns true for 'value'
        new TestCase("isInvalidAttribute returns true for the 'value' attribute", mock(Attributes.class), true, "any", false, "Invalid attribute [value]"), // 6. Attributes object itself is null
        new TestCase("Attributes object is null", null, false, null, false, "Attributes object is null"));
    }

    @Test
    void validateValueAttribute_delegatesToValidateGivenAttribute_andReturnsSelf() {
        // WHEN
        PreconditionValidator returned = validatorSpy.validateValueAttribute();
        // THEN
        assertSame(validatorSpy, returned, "validateValueAttribute should return the same PreconditionValidator instance (fluent API).");
        verify(validatorSpy, times(1)).validateGivenAttribute(JoranConstants.VALUE_ATTR);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("testCases")
    void validateValueAttribute_cases(TestCase tc) {
        // -----------------------------------------------------------------
        // Arrange – create the validator with the appropriate Attributes mock
        // -----------------------------------------------------------------
        PreconditionValidator validator = createValidator(tc.attrs);
        // reset the valid flag to true for every case (constructor sets it to true)
        validator.valid = true;
        // -----------------------------------------------------------------
        // Configure the Attributes mock (if present)
        // -----------------------------------------------------------------
        if (tc.attrs != null) {
            // The validator will call attrs.getValue(JoranConstants.VALUE_ATTR)
            when(tc.attrs.getValue(JoranConstants.VALUE_ATTR)).thenReturn(tc.attributeValue);
        }
        // -----------------------------------------------------------------
        // Optionally stub isInvalidAttribute() to force the "invalid attribute" branch
        // -----------------------------------------------------------------
        PreconditionValidator validatorSpy = spy(validator);
        if (tc.stubIsInvalid) {
            doReturn(true).when(validatorSpy).isInvalidAttribute(JoranConstants.VALUE_ATTR);
        } else {
            doReturn(false).when(validatorSpy).isInvalidAttribute(JoranConstants.VALUE_ATTR);
        }
        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        PreconditionValidator returned = validatorSpy.validateValueAttribute();
        // -----------------------------------------------------------------
        // Assert – fluent API contract
        // -----------------------------------------------------------------
        assertSame(validatorSpy, returned, "validateValueAttribute must return the same PreconditionValidator instance (fluent API).");
        // -----------------------------------------------------------------
        // Assert – validity flag
        // -----------------------------------------------------------------
        assertEquals(tc.expectValid, validatorSpy.isValid(), "Validity flag does not match the expectation for case: " + tc.description);
        // -----------------------------------------------------------------
        // Assert – error logging (if any)
        // -----------------------------------------------------------------
        if (tc.expectedErrorSubstring != null) {
            // The implementation uses either addMissingAttributeError or addError.
            // Both end up calling ContextAwareBase.addError(String).  We verify that
            // an error containing the expected substring was logged.
            verify(validatorSpy, atLeastOnce()).addError(argThat(msg -> msg != null && msg.contains(tc.expectedErrorSubstring)));
        } else {
            // No error should be logged.
            verify(validatorSpy, never()).addError(anyString());
        }
        // Verify that the delegate method was indeed called with the correct constant.
        verify(validatorSpy, times(1)).validateGivenAttribute(JoranConstants.VALUE_ATTR);
    }
}
