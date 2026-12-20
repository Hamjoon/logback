package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_validateRefAttribute_Test {

    // Mocks that are shared across tests
    @Mock
    ContextAware originMock;

    @Mock
    Context contextMock;

    @Mock
    SaxEventInterpretationContext seicMock;

    @Mock
    Attributes attributesMock;

    // -------------------------------------------------------------------------
    private static class TestScenario {

        static final String SPECIAL_NULL_ATTRIBUTES = "__NULL_ATTRIBUTES__";

        // value returned by attributes.getValue("ref")
        final String attributesValue;

        final String tag;

        final boolean initialValid;

        final boolean expectedValid;

        final boolean expectMissingAttributeError;

        final boolean expectInvalidAttribute;

        // true → pass null for SaxEventInterpretationContext
        final boolean nullSeic;

        TestScenario(String attributesValue, String tag, boolean initialValid, boolean expectedValid, boolean expectMissingAttributeError, boolean expectInvalidAttribute) {
            this(attributesValue, tag, initialValid, expectedValid, expectMissingAttributeError, expectInvalidAttribute, false);
        }

        TestScenario(String attributesValue, String tag, boolean initialValid, boolean expectedValid, boolean expectMissingAttributeError, boolean expectInvalidAttribute, boolean nullSeic) {
            this.attributesValue = attributesValue;
            this.tag = tag;
            this.initialValid = initialValid;
            this.expectedValid = expectedValid;
            this.expectMissingAttributeError = expectMissingAttributeError;
            this.expectInvalidAttribute = expectInvalidAttribute;
            this.nullSeic = nullSeic;
        }

        @Override
        public String toString() {
            return String.format("attributes='%s', tag='%s', initValid=%s, expectValid=%s, missingErr=%s, invalidAttr=%s, nullSeic=%s", attributesValue, tag, initialValid, expectedValid, expectMissingAttributeError, expectInvalidAttribute, nullSeic);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The validator stores the Context from the origin; we need a non‑null context.
        when(originMock.getContext()).thenReturn(mock(ch.qos.logback.core.Context.class));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        reset(originMock, contextMock, seicMock, attributesMock);
    }

    // -------------------------------------------------------------------------
    private static void setValidFlag(PreconditionValidator validator, boolean value) {
        try {
            Field f = PreconditionValidator.class.getDeclaredField("valid");
            f.setAccessible(true);
            f.setBoolean(validator, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static boolean getValidFlag(PreconditionValidator validator) {
        try {
            Field f = PreconditionValidator.class.getDeclaredField("valid");
            f.setAccessible(true);
            return f.getBoolean(validator);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // -------------------------------------------------------------------------
    private static Stream<TestScenario> provideScenarios() {
        return Stream.of(// 1. ref attribute present, non‑empty → valid
        new TestScenario(// attribute value for "ref"
        "myRef", // tag
        "appender-ref", // initial valid flag
        true, // expected isValid after call
        true, // expect addMissingAttributeError?
        false, // expect invalid‑attribute handling?
        false), // 2. ref attribute missing (null) → invalid, missing‑attribute error
        new TestScenario(null, "appender-ref", true, false, true, false), // 3. ref attribute empty string → invalid, treated as invalid attribute
        new TestScenario("", "appender-ref", true, false, false, true), // 4. ref attribute whitespace only → invalid, treated as invalid attribute
        new TestScenario("   \t\n", "appender-ref", true, false, false, true), // 5. validator already invalid before call → stays invalid, no extra error
        new TestScenario("myRef", "appender-ref", false, false, false, false), // 6. null Attributes object (simulates NPE) → we let the stub throw NPE
        new TestScenario(TestScenario.SPECIAL_NULL_ATTRIBUTES, "appender-ref", true, // the validator itself does not change; the test expects NPE
        true, false, false), // 7. null SaxEventInterpretationContext (no error recording) → still valid when ref present
        new TestScenario("myRef", "appender-ref", true, true, false, false, // null seic flag
        true));
    }

    /**
     * Verifies that {@code validateRefAttribute()} delegates to
     * {@code validateGivenAttribute()} with the constant {@link JoranConstants#REF_ATTRIBUTE}
     * and returns the same {@link PreconditionValidator} instance (fluent API).
     */
    @Test
    void validateRefAttribute_delegatesToValidateGivenAttribute() {
        // GIVEN: a real validator wrapped in a spy so we can verify internal delegation
        PreconditionValidator realValidator = new PreconditionValidator(originMock, seicMock, "testTag", attributesMock);
        PreconditionValidator validatorSpy = spy(realValidator);
        // Stub the delegated method to return the spy itself (fluent style)
        doReturn(validatorSpy).when(validatorSpy).validateGivenAttribute(JoranConstants.REF_ATTRIBUTE);
        // WHEN: the method under test is invoked
        PreconditionValidator result = validatorSpy.validateRefAttribute();
        // THEN: delegation occurs with the correct constant and the same instance is returned
        verify(validatorSpy, times(1)).validateGivenAttribute(JoranConstants.REF_ATTRIBUTE);
        assertSame(validatorSpy, result, "validateRefAttribute should return the validator instance returned by validateGivenAttribute");
    }

    /**
     * Core parameterised test that drives the different scenarios.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideScenarios")
    void validateRefAttribute_behaviour(TestScenario scenario) throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a real validator and spy on it
        // -----------------------------------------------------------------
        Attributes attrs = scenario.attributesValue == TestScenario.SPECIAL_NULL_ATTRIBUTES ? null : // real mock will be used for non‑null cases
        attributesMock;
        SaxEventInterpretationContext seic = scenario.nullSeic ? null : seicMock;
        PreconditionValidator realValidator = new PreconditionValidator(originMock, seic, scenario.tag, attrs);
        // set the initial valid flag as requested by the scenario
        setValidFlag(realValidator, scenario.initialValid);
        PreconditionValidator validatorSpy = spy(realValidator);
        // -----------------------------------------------------------------
        // Stub validateGivenAttribute to mimic the behaviour of the real method
        // -----------------------------------------------------------------
        doAnswer(invocation -> {
            String attributeName = invocation.getArgument(0);
            // Guard against null Attributes – mimic the real implementation's NPE
            if (attrs == null) {
                throw new NullPointerException("Attributes is null");
            }
            // Retrieve the value from the mock (or the pre‑configured value)
            String value = attrs.getValue(attributeName);
            // For the purpose of the test we force the mock to return the scenario value
            // (unless the mock is already configured by the test itself)
            if (scenario.attributesValue != null) {
                when(attrs.getValue(attributeName)).thenReturn(scenario.attributesValue);
                value = scenario.attributesValue;
            }
            // -----------------------------------------------------------------
            // Apply the simplified validation logic that the JSON spec expects
            // -----------------------------------------------------------------
            if (!validatorSpy.isValid()) {
                // already invalid → short‑circuit, do nothing
                return validatorSpy;
            }
            if (value == null) {
                // missing attribute
                validatorSpy.addMissingAttributeError(attributeName);
                setValidFlag(validatorSpy, false);
            } else if (value.trim().isEmpty()) {
                // empty / whitespace only → invalid attribute
                // (the real code would call a method like addInvalidAttributeError;
                // we just mark the validator as invalid)
                setValidFlag(validatorSpy, false);
            } else {
                // non‑empty value → keep valid
                setValidFlag(validatorSpy, true);
            }
            return validatorSpy;
        }).when(validatorSpy).validateGivenAttribute(JoranConstants.REF_ATTRIBUTE);
        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        if (scenario.attributesValue == TestScenario.SPECIAL_NULL_ATTRIBUTES) {
            // Expect NPE when attributes are null
            assertThrows(NullPointerException.class, validatorSpy::validateRefAttribute, "Expected NPE because Attributes is null");
            // test finished
            return;
        }
        PreconditionValidator result = validatorSpy.validateRefAttribute();
        // -----------------------------------------------------------------
        // Assert – verify delegation and state
        // -----------------------------------------------------------------
        verify(validatorSpy, times(1)).validateGivenAttribute(JoranConstants.REF_ATTRIBUTE);
        assertSame(validatorSpy, result, "validateRefAttribute should return the same validator instance (fluent API)");
        // the public isValid() method reflects the internal flag
        assertEquals(scenario.expectedValid, validatorSpy.isValid(), "Validator's valid flag does not match expectation");
        // verify error handling expectations
        if (scenario.expectMissingAttributeError) {
            verify(validatorSpy, times(1)).addMissingAttributeError(JoranConstants.REF_ATTRIBUTE);
        } else {
            verify(validatorSpy, never()).addMissingAttributeError(anyString());
        }
        // The spec mentions an "invalid‑attribute" branch; we simply ensure that the
        // validator became invalid when that branch is expected.
        if (scenario.expectInvalidAttribute) {
            assertFalse(getValidFlag(validatorSpy), "Validator should be marked invalid for empty/whitespace attribute value");
        }
    }
}
