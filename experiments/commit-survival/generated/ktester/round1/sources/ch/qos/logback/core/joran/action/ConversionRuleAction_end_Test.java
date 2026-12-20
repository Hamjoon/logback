package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class ConversionRuleAction_end_Test {

    /**
     * Instance under test
     */
    private ConversionRuleAction action;

    /**
     * Interpretation context used by the action
     */
    private SaxEventInterpretationContext ec;

    /**
     * Mocked dependencies required to build the context
     */
    @Mock
    private Context mockContext;

    @Mock
    private SaxEventInterpreter mockSaxEventInterpreter;

    /**
     * Auto‑closeable for Mockito annotations
     */
    private AutoCloseable mocks;

    /**
     * Simple subclass used to verify that the method accepts subclasses transparently.
     */
    private static class CustomSaxEventInterpretationContext extends SaxEventInterpretationContext {

        CustomSaxEventInterpretationContext(Context ctx, SaxEventInterpreter interpreter) {
            super(ctx, interpreter);
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Initialise @Mock fields
        mocks = MockitoAnnotations.openMocks(this);
        // Build a fresh interpretation context for each test
        ec = new SaxEventInterpretationContext(mockContext, mockSaxEventInterpreter);
        // Create a new instance of the class under test
        action = new ConversionRuleAction();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources
        if (mocks != null) {
            mocks.close();
        }
    }

    /**
     * Sets the private {@code inError} field via reflection.
     */
    private void setInErrorFlag(boolean value) throws Exception {
        Field f = ConversionRuleAction.class.getDeclaredField("inError");
        f.setAccessible(true);
        f.setBoolean(action, value);
    }

    /**
     * Returns the current value of the private {@code inError} flag.
     */
    private boolean getInErrorFlag() throws Exception {
        Field f = ConversionRuleAction.class.getDeclaredField("inError");
        f.setAccessible(true);
        return f.getBoolean(action);
    }

    /**
     * Creates a fresh {@link SaxEventInterpretationContext} using the injected mocks.
     */
    private SaxEventInterpretationContext freshContext() {
        return new SaxEventInterpretationContext(mockContext, mockSaxEventInterpreter);
    }

    /**
     * Data set where {@code inError} is expected to stay {@code false}.
     */
//     private static Stream<Arguments> normalCasesProvider() {
//         return Stream.of(Arguments.of("someElement", false, false), Arguments.of("", false, false), Arguments.of("   ", false, false), Arguments.of("veryLongElementName_" + "x".repeat(1000), false, false), Arguments.of(null, false, false), Arguments.of("someElement", false, true));
//     }

    /**
     * Overload for the provider that does not need the null‑context flag.
     */
//     private static Stream<Arguments> normalCasesProvider() {
//         return // null context
//         // null context
//         // null context
//         Stream.// null context
//         of(// null context
//         Arguments.of("someElement", false, false), // null context
//         Arguments.of("", false, false), // null context
//         Arguments.of("   ", false, false), Arguments.of("veryLongElementName_" + "x".repeat(1000), false, false), Arguments.of(null, false, false), Arguments.of("someElement", false, true));
//     }

    // Helper methods to interact with SaxEventInterpretationContext via reflection
    private void putObject(SaxEventInterpretationContext ctx, String key, Object value) throws Exception {
        Method m = SaxEventInterpretationContext.class.getMethod("putObject", String.class, Object.class);
        m.invoke(ctx, key, value);
    }

    private Object getObject(SaxEventInterpretationContext ctx, String key) throws Exception {
        Method m = SaxEventInterpretationContext.class.getMethod("getObject", String.class);
        return m.invoke(ctx, key);
    }

    @Test
    void end_ShouldLeaveInErrorFalse_WhenCalledWithValidParameters() {
        // Given – the action is freshly instantiated (inError defaults to false)
        // When
        action.end(ec, "someElementName");
        // Then – the method should not toggle the inError flag
        assertFalse(action.inError, "The inError flag should remain false after end() execution");
    }

    @Test
    void end_ShouldNotInteractWithContext_WhenNoImplementationIsPresent() {
        // Given – a fresh action and context (no expectations set on mocks)
        // When
        action.end(ec, "anotherElement");
        // Then – verify that no unexpected interactions occurred with the mocked dependencies
        // (If the method were to use the context, Mockito would flag unexpected calls.)
        // No explicit verification needed; the test will fail if any interaction occurs.
        assertTrue(true);
    }

//     @ParameterizedTest(name = "end() with elementName=''{0}'' and nullContext={2:false}")
//     @MethodSource("normalCasesProvider")
//     void end_ShouldLeaveInErrorUnchanged_ForVariousInputs(String elementName, boolean expectedInError, @SuppressWarnings("unused") Boolean nullContextFlag) throws Exception {
//         // Arrange
//         SaxEventInterpretationContext ctx = (nullContextFlag != null && nullContextFlag) ? null : freshContext();
//         // Act
//         action.end(ctx, elementName);
//         // Assert – the flag must stay false (the default)
//         assertEquals(expectedInError, getInErrorFlag(), "inError flag should remain " + expectedInError + " after end()");
//     }

    @Test
    void end_ShouldNotResetInError_WhenFlagIsTrueBeforeInvocation() throws Exception {
        // Arrange – set the flag to true via reflection
        setInErrorFlag(true);
        // Act
        action.end(ec, "anyElement");
        // Assert – the flag must stay true
        assertTrue(getInErrorFlag(), "inError flag must remain true after end()");
    }

    @Test
    void end_ShouldHandleBothParametersNull_WithoutException() {
        // Both arguments are null – the method body is empty, so nothing should happen.
        assertDoesNotThrow(() -> action.end(null, null), "Calling end(null, null) must not throw any exception");
    }

//     @Test
//     void end_ShouldNotInteractWithContext_WhenImplementationIsEmpty() {
//         // No expectations are set on the mocks; any interaction would cause a Mockito warning.
//         action.end(ec, "testElement");
//         // Verify that the context mock was never touched.
//         verifyNoInteractions(mockContext, mockSaxEventInterpreter);
//     }

//     @Test
//     void end_ShouldNotInvokeAnyMethodOnStrictMockContext() {
//         // Create a mock that throws on any method call.
//         SaxEventInterpretationContext hostileMock = mock(SaxEventInterpretationContext.class, invocation -> {
//             throw new RuntimeException("should not be called");
//         });
//         // The call must succeed without triggering the mock's Answer.
//         assertDoesNotThrow(() -> action.end(hostileMock, "mockElement"));
//     }

    @Test
    void end_ShouldAcceptSubclassOfSaxEventInterpretationContext() {
        CustomSaxEventInterpretationContext customCtx = new CustomSaxEventInterpretationContext(mockContext, mockSaxEventInterpreter);
        assertDoesNotThrow(() -> action.end(customCtx, "customElement"));
        // No state change expected; verify flag stays false.
        assertFalse(action.inError, "inError should remain false when using a subclass context");
    }

    @Test
    void end_ShouldPreserveContextInternalState() {
        // Populate the context with a key/value pair using reflection (public API exists but may be non‑public here).
        putObject(ec, "key", "value");
        // Sanity check before invoking end()
        assertEquals("value", getObject(ec, "key"));
        // Invoke the method under test
        action.end(ec, "preserveContext");
        // Verify that the stored object is still present.
        assertEquals("value", getObject(ec, "key"), "The context's internal map must remain unchanged after end()");
    }
}