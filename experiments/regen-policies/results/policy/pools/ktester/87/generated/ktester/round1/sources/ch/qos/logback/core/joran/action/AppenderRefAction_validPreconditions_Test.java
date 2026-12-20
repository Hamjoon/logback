package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.action.PreconditionValidator;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AppenderRefAction_validPreconditions_Test {

    private TestableAppenderRefAction action;

    @Mock
    private SaxEventInterpretationContext mockContext;

    @Mock
    private Attributes mockAttributes;

    /**
     * Helper subclass to expose the protected method **
     */
    private static class TestableAppenderRefAction extends AppenderRefAction {

        boolean callValidPreconditions(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        action = new TestableAppenderRefAction();
    }

    /**
     * Provides test data for exception scenarios.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>intercon – the {@link SaxEventInterpretationContext} argument (may be null)</li>
     *   <li>name – the element name (may be null)</li>
     *   <li>attributes – the {@link Attributes} argument (may be null)</li>
     *   <li>expectedException – the exception class that should be propagated</li>
     *   <li>description – a short textual description (used only for readability)</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> exceptionScenarios() {
        // Helper mocks for non‑null arguments
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        Attributes attrsWithRef = mockAttributesWithRef("myAppender");
        Attributes attrsWithoutRef = mockAttributesWithoutRef();
        Attributes attrsWithEmptyRef = mockAttributesWithRef("");
        Attributes attrsWithWhitespaceRef = mockAttributesWithRef("   ");
        Attributes attrsWithInvalidRef = mockAttributesWithRef("invalid!@#");
        return Stream.of(// 1. Null SaxEventInterpretationContext → NPE
        org.junit.jupiter.params.provider.Arguments.of(null, "appenderRef", attrsWithRef, NullPointerException.class, "The SaxEventInterpretationContext argument is null, causing the validator to throw NPE."), // 2. Null element name → IllegalArgumentException
        org.junit.jupiter.params.provider.Arguments.of(ctx, null, attrsWithRef, IllegalArgumentException.class, "Element name is null; validator should reject it."), // 3. Null Attributes → NPE
        org.junit.jupiter.params.provider.Arguments.of(ctx, "appenderRef", null, NullPointerException.class, "Attributes object is null, leading to NPE when validator reads \"ref\"."), // 4. Missing \"ref\" attribute → IllegalArgumentException
        org.junit.jupiter.params.provider.Arguments.of(ctx, "appenderRef", attrsWithoutRef, IllegalArgumentException.class, "\"ref\" attribute missing; validator should throw IllegalArgumentException."), // 5. Empty \"ref\" value → IllegalArgumentException
        org.junit.jupiter.params.provider.Arguments.of(ctx, "appenderRef", attrsWithEmptyRef, IllegalArgumentException.class, "\"ref\" attribute empty; validator should reject it."), // 6. Whitespace only \"ref\" value → IllegalArgumentException
        org.junit.jupiter.params.provider.Arguments.of(ctx, "appenderRef", attrsWithWhitespaceRef, IllegalArgumentException.class, "\"ref\" attribute contains only whitespace; validator should reject it."), // 7. Invalid characters in \"ref\" → IllegalArgumentException
        org.junit.jupiter.params.provider.Arguments.of(ctx, "appenderRef", attrsWithInvalidRef, IllegalArgumentException.class, "\"ref\" attribute contains illegal characters; validator should reject it."));
    }

    private static Attributes mockAttributesWithRef(String refValue) {
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("ref")).thenReturn(refValue);
        // The validator may also call getLength or getQName; returning defaults is sufficient.
        when(attrs.getLength()).thenReturn(1);
        when(attrs.getQName(0)).thenReturn("ref");
        return attrs;
    }

    private static Attributes mockAttributesWithoutRef() {
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("ref")).thenReturn(null);
        when(attrs.getLength()).thenReturn(0);
        return attrs;
    }

    @Test
    void validPreconditions_returnsTrueWhenValidatorIsValid() {
        // Arrange: mock construction of PreconditionValidator
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // The constructor arguments are not needed for this test,
            // but we can verify them if desired.
            when(mock.isValid()).thenReturn(true);
        })) {
            // Act
            boolean result = action.callValidPreconditions(mockContext, "someName", mockAttributes);
            // Assert
            assertTrue(result, "validPreconditions should return true when validator reports valid");
            // Verify that a PreconditionValidator was created exactly once
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be instantiated");
            // Verify that the validator's validateRefAttribute() method was invoked
            PreconditionValidator validatorInstance = mocked.constructed().get(0);
            verify(validatorInstance, times(1)).validateRefAttribute();
            verify(validatorInstance, times(1)).isValid();
        }
    }

    @Test
    void validPreconditions_returnsFalseWhenValidatorIsInvalid() {
        // Arrange: mock construction of PreconditionValidator to return false
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            when(mock.isValid()).thenReturn(false);
        })) {
            // Act
            boolean result = action.callValidPreconditions(mockContext, "otherName", mockAttributes);
            // Assert
            assertFalse(result, "validPreconditions should return false when validator reports invalid");
            // Verify that validateRefAttribute() was still called
            PreconditionValidator validatorInstance = mocked.constructed().get(0);
            verify(validatorInstance, times(1)).validateRefAttribute();
            verify(validatorInstance, times(1)).isValid();
        }
    }

    @Test
    void validPreconditions_handlesNullArgumentsGracefully() {
        // Even if nulls are passed, the method should not throw NPE; the
        // PreconditionValidator will be constructed with those nulls and its
        // own logic will decide validity. Here we mock it to return true.
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> when(mock.isValid()).thenReturn(true))) {
            boolean result = action.callValidPreconditions(null, null, null);
            assertTrue(result, "Method should handle null arguments without throwing");
            PreconditionValidator validatorInstance = mocked.constructed().get(0);
            verify(validatorInstance, times(1)).validateRefAttribute();
        }
    }

    /**
     * Verifies that {@code validPreconditions} propagates the exceptions thrown by
     * {@link PreconditionValidator#validateRefAttribute()} for various invalid inputs.
     */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("exceptionScenarios")
    void testValidPreconditionsExceptions(SaxEventInterpretationContext intercon, String name, Attributes attributes, Class<? extends Throwable> expectedException, String description) {
        // Arrange: mock the construction of PreconditionValidator so that its
        // validateRefAttribute() throws the expected exception.
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // The validator is constructed with (this, intercon, name, attributes)
            // but we don't need to inspect those arguments for these tests.
            doThrow(expectedException).when(mock).validateRefAttribute();
        })) {
            // Act & Assert: the call should throw the expected exception.
            assertThrows(expectedException, () -> action.callValidPreconditions(intercon, name, attributes), () -> "Expected " + expectedException.getSimpleName() + " for scenario: " + description);
            // Verify that a PreconditionValidator instance was indeed created.
            assertEquals(1, mocked.constructed().size(), "A PreconditionValidator should be instantiated for each test case");
        }
    }
}
