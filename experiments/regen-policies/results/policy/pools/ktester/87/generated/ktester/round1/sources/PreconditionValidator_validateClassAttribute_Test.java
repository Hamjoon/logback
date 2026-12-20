package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_validateClassAttribute_Test {

    // ----- Mocks & test fixtures -------------------------------------------------
    @Mock
    ContextAware originMock;          // the ContextAware passed to the constructor

    @Mock
    Context contextMock;              // returned by originMock.getContext()

    @Mock
    SaxEventInterpreter interpreterMock; // required for SaxEventInterpretationContext ctor

    @Mock
    Attributes attributesMock;        // attributes supplied to the validator

    // real instance, built from the mocked Context
    SaxEventInterpretationContext seic;

    // spy of the class under test
    PreconditionValidator validatorSpy;

    // Helper class used by the parameterised test
    private static class Scenario {
        final String description;
        final String attributeValue;
        final boolean expectedValid;
        final String expectedErrorSubstring;

        Scenario(String description,
                 String attributeValue,
                 boolean expectedValid,
                 String expectedErrorSubstring) {
            this.description = description;
            this.attributeValue = attributeValue;
            this.expectedValid = expectedValid;
            this.expectedErrorSubstring = expectedErrorSubstring;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * (used by the validator) to fail with an ExceptionInInitializerError.
     */
    public static class BadClass {
        static {
            if (true) {
                throw new RuntimeException("Intentional failure during class initialization");
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Configure the ContextAware mock to return a (mocked) Context
        when(originMock.getContext()).thenReturn(contextMock);
        // Build a real SaxEventInterpretationContext using the mocked Context
        seic = new SaxEventInterpretationContext(contextMock, interpreterMock);
        // Create a real PreconditionValidator and then spy it so we can verify internal calls
        PreconditionValidator realValidator = new PreconditionValidator(originMock, seic, "testTag", attributesMock);
        validatorSpy = spy(realValidator);
        // Stub the delegated method to return the spy itself (fluent API)
        doReturn(validatorSpy).when(validatorSpy).validateGivenAttribute(Action.CLASS_ATTRIBUTE);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to avoid bleed‑over between tests
        reset(originMock, contextMock, interpreterMock, attributesMock, validatorSpy);
    }

    // Provide the five test scenarios
    private static Stream<Scenario> classAttributeScenarios() {
        return Stream.of(
                new Scenario("Valid, loadable class name", "java.lang.String", true, null),
                new Scenario("Missing \"class\" attribute", null, false, "Missing required attribute [class]"),
                new Scenario("Empty \"class\" attribute value", "", false, "Attribute [class] cannot be empty"),
                new Scenario("Non‑existent class name", "com.example.DoesNotExist", false, "Class [com.example.DoesNotExist] could not be loaded"),
                new Scenario("Class that throws an exception during loading", BadClass.class.getName(), false,
                        "Class [" + BadClass.class.getName() + "] could not be instantiated")
        );
    }

    // ----- Tests -----------------------------------------------------------------
    @Test
    void validateClassAttribute_delegatesToValidateGivenAttribute_andReturnsSelf() {
        // WHEN
        PreconditionValidator returned = validatorSpy.validateClassAttribute();
        // THEN
        verify(validatorSpy, times(1)).validateGivenAttribute(Action.CLASS_ATTRIBUTE);
        assertSame(validatorSpy, returned,
                "validateClassAttribute should return the same validator instance");
    }

    @Test
    void validateClassAttribute_doesNotAlterValidityWhenDelegateIsNoOp() {
        // GIVEN
        assertTrue(validatorSpy.isValid(),
                "pre‑condition: validator should start as valid");
        // WHEN
        validatorSpy.validateClassAttribute();
        // THEN
        assertTrue(validatorSpy.isValid(),
                "validator should remain valid after a no‑op delegation");
    }

    /**
     * Parameterised test that executes {@link PreconditionValidator#validateClassAttribute()}
     * for each scenario defined above.
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("classAttributeScenarios")
    void validateClassAttribute_behaviourPerScenario(Scenario sc) {
        // ---------------------------------------------------------------------
        // Arrange
        // ---------------------------------------------------------------------
        when(attributesMock.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(sc.attributeValue);
        PreconditionValidator validator = new PreconditionValidator(originMock, seic, "testTag", attributesMock);
        assertTrue(validator.isValid(),
                "Validator should start in a valid state before validation");

        // ---------------------------------------------------------------------
        // Act
        // ---------------------------------------------------------------------
        PreconditionValidator returned = validator.validateClassAttribute();

        // ---------------------------------------------------------------------
        // Assert
        // ---------------------------------------------------------------------
        // 1) Fluent API – the same instance must be returned
        assertSame(validator, returned,
                "validateClassAttribute should return the same validator instance");

        // 2) Validity flag must match expectation
        assertEquals(sc.expectedValid, validator.isValid(),
                "Validity flag does not match expectation for scenario: " + sc.description);

        // 3) Error handling – verify interaction with the ContextAware mock
        if (sc.expectedErrorSubstring != null) {
            verify(originMock, times(1)).addError(argThat(msg -> msg != null && msg.contains(sc.expectedErrorSubstring)));
            verifyNoMoreInteractions(originMock);
        } else {
            verify(originMock, never()).addError(anyString());
        }
    }
}