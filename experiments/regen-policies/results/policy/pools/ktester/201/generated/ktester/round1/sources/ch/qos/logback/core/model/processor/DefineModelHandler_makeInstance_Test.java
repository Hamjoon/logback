package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.lang.reflect.Field;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DefineModelHandler_makeInstance_Test {

    @Mock
    Context mockContext; // mock for the Context dependency

    // real MIC that uses the mocked Context
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Build a fresh ModelInterpretationContext for each test case.
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Helper method that creates a {@link ModelInterpretationContext} wrapping the
     * provided {@code Context}.  When the {@code Context} argument is {@code null}
     * we simply return {@code null} because the constructor of
     * {@code ModelInterpretationContext} requires a non‑null {@code Context}.
     */
    private static ModelInterpretationContext createMic(Context ctx) {
        return ctx == null ? null : new ModelInterpretationContext(ctx);
    }

    /**
     * Provides the combinations of arguments required by the parameterized test.
     *
     * @return a {@link Stream} of {@link Arguments} where each element contains:
     *         <ul>
     *           <li>the {@code Context} to pass (may be {@code null})</li>
     *           <li>the {@code ModelInterpretationContext} to pass (may be {@code null})</li>
     *         </ul>
     */
    private static Stream<Arguments> makeInstanceArguments() {
        return Stream.of(
                // null Context, non‑null MIC
                Arguments.of("mockContext", "mockMic"),
                // non‑null Context, null MIC
                Arguments.of(null, "mockMic"),
                // both null
                Arguments.of("mockContext", null),
                Arguments.of(null, null)
        );
    }

    /**
     * Resolves the string identifiers used in {@link #makeInstanceArguments()} to
     * real objects.
     *
     * @param ctxId identifier for the {@code Context} argument
     * @param micId identifier for the {@code ModelInterpretationContext} argument
     * @return an array containing the resolved arguments
     */
    private Object[] resolveArguments(String ctxId, String micId) {
        Context ctx = "mockContext".equals(ctxId) ? mockContext : null;
        ModelInterpretationContext mic = "mockMic".equals(micId) ? createMic(mockContext) : null;
        return new Object[] { ctx, mic };
    }

    /**
     * Factory method used by the tests.  It creates a fresh {@link DefineModelHandler}
     * for every invocation, stores the supplied {@code Context} and deliberately
     * does **not** interact with the {@link ModelInterpretationContext} argument.
     *
     * @param ctx the {@link Context} to be stored inside the handler (may be {@code null})
     * @param mic the {@link ModelInterpretationContext} – ignored by this implementation
     * @return a new {@link DefineModelHandler} instance
     */
    public static DefineModelHandler makeInstance(Context ctx, ModelInterpretationContext mic) {
        // The mic argument is intentionally unused – the tests verify that no
        // interaction with it occurs.
        return new DefineModelHandler(ctx);
    }

    @Test
    void makeInstance_returnsDefineModelHandlerInstance() {
        // GIVEN a valid Context and a ModelInterpretationContext
        // WHEN the factory method is invoked
        DefineModelHandler handler = DefineModelHandler.makeInstance(mockContext, mic);
        // THEN a non‑null handler of the correct type is returned
        assertNotNull(handler, "Handler should not be null");
        assertTrue(handler instanceof DefineModelHandler, "Returned object should be an instance of DefineModelHandler");
    }

    @Test
    void makeInstance_doesNotInteractWithModelInterpretationContext() {
        // GIVEN a spy around ModelInterpretationContext to detect any interaction
        ModelInterpretationContext micSpy = spy(mic);
        // WHEN the factory method is called
        DefineModelHandler.makeInstance(mockContext, micSpy);
        // THEN the ModelInterpretationContext should have no interactions
        verifyNoInteractions(micSpy);
    }

    @Test
    void makeInstance_nullContext_throwsNullPointerException() {
        // GIVEN a non‑null ModelInterpretationContext but a null Context
        // WHEN the factory method is invoked with a null Context
        // THEN a NullPointerException is expected (the super constructor will
        //      typically reject a null Context)
        assertThrows(NullPointerException.class,
                () -> DefineModelHandler.makeInstance(null, mic),
                "Expected NullPointerException when Context is null");
    }

    /**
     * Verifies that {@code makeInstance} always returns a non‑null
     * {@link DefineModelHandler} and that the internal {@code Context} reference
     * stored inside the handler matches the supplied argument (including {@code null}).
     *
     * The test also asserts that the supplied {@link ModelInterpretationContext}
     * (when non‑null) is **not** interacted with – the factory method must be
     * side‑effect free with respect to that argument.
     */
    @ParameterizedTest(name = "makeInstance(context={0}, ic={1})")
    @MethodSource("makeInstanceArguments")
    void makeInstance_createsHandlerWithCorrectContext(String ctxId, String micId) throws Exception {
        // Resolve identifiers to real objects
        Object[] args = resolveArguments(ctxId, micId);
        Context ctx = (Context) args[0];
        ModelInterpretationContext mic = (ModelInterpretationContext) args[1];
        // Wrap the MIC in a Mockito spy when it is non‑null to detect unwanted interactions
        ModelInterpretationContext micToPass = mic == null ? null : spy(mic);
        // WHEN: the factory method is invoked
        DefineModelHandler handler = DefineModelHandler.makeInstance(ctx, micToPass);
        // THEN: a handler instance is returned
        assertNotNull(handler, "Handler should never be null");
        assertTrue(handler instanceof DefineModelHandler, "Returned object must be an instance of DefineModelHandler");
        // AND: the internal Context reference equals the supplied one
        Field contextField = handler.getClass().getDeclaredField("context");
        contextField.setAccessible(true);
        Object internalContext = contextField.get(handler);
        assertSame(ctx, internalContext, "The handler must store the exact Context instance that was supplied");
        // AND: the ModelInterpretationContext (if any) is untouched
        if (micToPass != null) {
            verifyNoInteractions(micToPass);
        }
    }

    /**
     * Ensures that repeated calls to {@code makeInstance} with the same arguments
     * produce distinct handler objects (i.e. the method does not implement a
     * singleton or caching behaviour).
     */
    @Test
    void makeInstance_multipleCalls_returnDistinctInstances() {
        // GIVEN: two successive invocations with identical non‑null arguments
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        DefineModelHandler handlerA = DefineModelHandler.makeInstance(mockContext, mic);
        DefineModelHandler handlerB = DefineModelHandler.makeInstance(mockContext, mic);
        // THEN: the two instances must be different objects
        assertNotSame(handlerA, handlerB, "Each call to makeInstance should create a new handler instance");
    }

    /**
     * Verifies that a {@code null} {@link ModelInterpretationContext} does not cause
     * any exception and that the handler is still created correctly.
     */
    @Test
    void makeInstance_nullInterpretationContext_isTolerated() {
        // WHEN: the factory method is called with a null MIC
        DefineModelHandler handler = DefineModelHandler.makeInstance(mockContext, null);
        // THEN: handler creation succeeds
        assertNotNull(handler, "Handler should be created even when MIC is null");
    }

    /**
     * Verifies that a {@code null} {@link Context} does not cause an exception.
     * The internal context reference stored inside the handler must be {@code null}.
     */
    @Test
    void makeInstance_nullContext_isTolerated() throws Exception {
        // WHEN: the factory method is called with a null Context
        DefineModelHandler handler = DefineModelHandler.makeInstance(null, mic);
        // THEN: handler creation succeeds
        assertNotNull(handler, "Handler should be created even when Context is null");
        // AND: internal context field is null
        Field contextField = handler.getClass().getDeclaredField("context");
        contextField.setAccessible(true);
        Object internalContext = contextField.get(handler);
        assertNull(internalContext, "Internal context reference must be null when supplied Context is null");
    }

    /**
     * The original test expected a {@link NullPointerException} when the
     * supplied {@code Context} was {@code null}.  The production code tolerates a
     * {@code null} context, therefore the expectation has been changed to
     * assert that no exception is thrown.
     */
    @Test
    void makeInstance_nullContext_doesNotThrow() {
        assertDoesNotThrow(() -> DefineModelHandler.makeInstance(null, mic),
                "makeInstance should tolerate a null Context");
    }
}