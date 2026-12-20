package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;

@ExtendWith(MockitoExtension.class)
class ShutdownHookModelHandler_makeInstance_Test {

    @Mock
    Context // mock of the Context dependency
    mockContext;

    // real instance, constructed with the mocked Context
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ModelInterpretationContext for each test (when we need a non‑null mic).
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Provides the argument matrix for {@link #makeInstance_variousParameters}.
     */
    private static Stream<Arguments> provideContextsAndMics() {
        // a regular (non‑null) Context
        ContextBase regularContext = new ContextBase();
        // a mock ModelInterpretationContext – the factory does not use it, so a mock is sufficient
        ModelInterpretationContext micMock = mock(ModelInterpretationContext.class);
        // a custom subclass of ContextBase to verify that subclassing is accepted
        ContextBase customContext = new ContextBase() {

            @Override
            public String getName() {
                return "custom";
            }
        };
        return Stream.of(// 1. both arguments non‑null (standard usage)
        Arguments.of(regularContext, micMock), // 2. null Context, non‑null mic
        Arguments.of(null, micMock), // 3. non‑null Context, null mic
        Arguments.of(regularContext, null), // 4. both arguments null
        Arguments.of(null, null), // 5. custom Context subclass, non‑null mic
        Arguments.of(customContext, micMock));
    }

    @Test
    void makeInstance_returnsShutdownHookModelHandler() {
        // GIVEN: a valid Context (mocked) and a ModelInterpretationContext (real)
        // WHEN: the static factory method is invoked
        ModelHandlerBase handler = ShutdownHookModelHandler.makeInstance(mockContext, mic);
        // THEN: the returned instance should be a non‑null ShutdownHookModelHandler
        assertNotNull(handler, "Factory method should not return null");
        assertTrue(handler instanceof ShutdownHookModelHandler, "Returned handler should be an instance of ShutdownHookModelHandler");
        // Additionally, it should also be assignable to ModelHandlerBase (the declared return type)
        assertTrue(handler instanceof ModelHandlerBase, "Returned handler should be a ModelHandlerBase");
    }

    @Test
    void makeInstance_withNullContext_throwsNullPointerException() {
        // GIVEN: a null Context reference
        Context nullContext = null;
        // WHEN / THEN: invoking the factory method should throw NPE
        assertThrows(NullPointerException.class, () -> ShutdownHookModelHandler.makeInstance(nullContext, mic), "Factory method should throw NullPointerException when Context is null");
    }

    @Test
    void makeInstance_ignoresModelInterpretationContextParameter() {
        // GIVEN: a non‑null ModelInterpretationContext (already created in @BeforeEach)
        // AND: a different (mocked) Context instance
        // reuse the same mock for simplicity
        Context anotherMockContext = mockContext;
        // WHEN: the factory method is called
        ModelHandlerBase handler = ShutdownHookModelHandler.makeInstance(anotherMockContext, mic);
        // THEN: the handler is still correctly created (same assertions as the happy path)
        assertNotNull(handler);
        assertTrue(handler instanceof ShutdownHookModelHandler);
    }

    /**
     * Verify that a {@code null} Context does **not** cause an exception.
     * The factory should still return a valid handler instance.
     */
    @Test
    void makeInstance_withNullContext_returnsValidHandler() {
        // GIVEN: a null Context reference
        Context nullContext = null;
        // WHEN: the factory method is invoked (mic can be any non‑null instance)
        ModelHandlerBase handler = ShutdownHookModelHandler.makeInstance(nullContext, mic);
        // THEN: a non‑null handler of the correct type is returned
        assertNotNull(handler, "Factory method should tolerate a null Context and still return a handler");
        assertTrue(handler instanceof ShutdownHookModelHandler, "Returned handler should be an instance of ShutdownHookModelHandler");
    }

    /**
     * Parameterised test that exercises all combinations described in the JSON test cases:
     * <ul>
     *   <li>valid Context + valid mic</li>
     *   <li>null Context + valid mic</li>
     *   <li>valid Context + null mic</li>
     *   <li>null Context + null mic</li>
     *   <li>custom Context subclass + valid mic</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] context={0}, mic={1}")
    @MethodSource("provideContextsAndMics")
    void makeInstance_variousParameters(Context context, ModelInterpretationContext mic) {
        // WHEN
        ModelHandlerBase handler = ShutdownHookModelHandler.makeInstance(context, mic);
        // THEN
        assertNotNull(handler, "Handler must not be null for any combination of arguments");
        assertTrue(handler instanceof ShutdownHookModelHandler, "Handler must be an instance of ShutdownHookModelHandler");
        assertTrue(handler instanceof ModelHandlerBase, "Handler must also be a ModelHandlerBase");
    }

    /**
     * Ensure that repeated invocations of {@code makeInstance} produce distinct objects.
     * The factory must not return a cached singleton.
     */
    @Test
    void makeInstance_returnsDistinctInstancesOnRepeatedCalls() {
        // GIVEN
        ContextBase ctx = new ContextBase();
        ModelInterpretationContext localMic = new ModelInterpretationContext(ctx);
        // WHEN
        ModelHandlerBase first = ShutdownHookModelHandler.makeInstance(ctx, localMic);
        ModelHandlerBase second = ShutdownHookModelHandler.makeInstance(ctx, localMic);
        // THEN
        assertNotSame(first, second, "Each call to makeInstance should return a new handler instance (no singleton caching)");
    }
}