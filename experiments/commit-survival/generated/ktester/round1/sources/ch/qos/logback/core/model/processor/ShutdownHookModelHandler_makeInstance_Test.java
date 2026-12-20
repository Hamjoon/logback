package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ShutdownHookModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShutdownHookModelHandler_makeInstance_Test {

    @Mock
    Context // provided by Mockito
    mockContext;

    private ModelInterpretationContext mic;

    /**
     * Simple holder for the two parameters – makes the stream more readable.
     */
    private static class ArgumentsHolder {

        final Context context;

        final ModelInterpretationContext mic;

        ArgumentsHolder(Context context, ModelInterpretationContext mic) {
            this.context = context;
            this.mic = mic;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default we create a fresh ModelInterpretationContext that wraps the mocked Context.
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Provides combinations of (Context, ModelInterpretationContext) for the
     *  {@code makeInstance} method.
     */
    private static Stream<ArgumentsHolder> instanceCreationArguments() {
        return Stream.of(// both non‑null mocks
        new ArgumentsHolder(mock(Context.class), mock(ModelInterpretationContext.class)), // null context, non‑null mic
        new ArgumentsHolder(null, mock(ModelInterpretationContext.class)), // non‑null context, null mic
        new ArgumentsHolder(mock(Context.class), null), // both null
        new ArgumentsHolder(null, null), // real ContextBase, mock mic
        new ArgumentsHolder(new ContextBase(), mock(ModelInterpretationContext.class)));
    }

    @Test
    void makeInstance_returnsShutdownHookModelHandler_withProvidedContext() {
        // GIVEN
        // mockContext is already prepared by Mockito; mic is constructed in @BeforeEach.
        // WHEN
        ModelHandlerBase handler = ShutdownHookModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof ShutdownHookModelHandler, "Returned handler should be an instance of ShutdownHookModelHandler");
        // Verify that the handler holds the same Context instance that was supplied.
        // The Context field is defined in the superclass ModelHandlerBase (protected),
        // but we cannot access it directly. Instead we rely on behavior:
        // calling getContext() (inherited from ModelHandlerBase) should return the same mock.
        assertEquals(mockContext, handler.getContext(), "Handler's context should be the same as the one supplied to makeInstance");
    }

    @Test
    void makeInstance_withNullContext_throwsNullPointerException() {
        // GIVEN
        Context nullContext = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ShutdownHookModelHandler.makeInstance(nullContext, mic), "makeInstance should throw NPE when context is null");
    }

    /**
     * Verify that {@code makeInstance} always returns a non‑null instance of
     * {@link ShutdownHookModelHandler} (which also implements {@link ModelHandlerBase}),
     * regardless of whether the supplied arguments are {@code null} or mocks.
     */
    @ParameterizedTest(name = "[{index}] context={0}, mic={1}")
    @MethodSource("instanceCreationArguments")
    void makeInstance_returnsValidHandler(ArgumentsHolder args) {
        // WHEN
        ModelHandlerBase handler = ShutdownHookModelHandler.makeInstance(args.context, args.mic);
        // THEN
        assertNotNull(handler, "makeInstance must not return null");
        assertTrue(handler instanceof ShutdownHookModelHandler, "Returned handler should be an instance of ShutdownHookModelHandler");
        // The returned type also implements ModelHandlerBase by inheritance, already asserted by type.
    }

    /**
     * Ensure that the handler created with a real {@link ContextBase} behaves the same
     * as when a mock is supplied – i.e. the instance is created without exception.
     */
    @Test
    void makeInstance_withRealContext_returnsHandler() {
        // GIVEN
        Context realContext = new ContextBase();
        // WHEN
        ModelHandlerBase handler = ShutdownHookModelHandler.makeInstance(realContext, mic);
        // THEN
        assertNotNull(handler);
        assertTrue(handler instanceof ShutdownHookModelHandler);
    }

    /**
     * Two successive calls with identical arguments must return two distinct objects.
     * This proves that the factory method does not implement any caching or singleton logic.
     */
    @Test
    void makeInstance_multipleCallsDistinct_instancesAreDifferent() {
        // GIVEN
        // reuse the mock from the test fixture
        Context ctx = mockContext;
        ModelInterpretationContext micLocal = mic;
        // WHEN
        ModelHandlerBase first = ShutdownHookModelHandler.makeInstance(ctx, micLocal);
        ModelHandlerBase second = ShutdownHookModelHandler.makeInstance(ctx, micLocal);
        // THEN
        assertNotSame(first, second, "Each call to makeInstance should produce a new object");
        assertTrue(first instanceof ShutdownHookModelHandler);
        assertTrue(second instanceof ShutdownHookModelHandler);
    }

    /**
     * After construction the internal fields {@code inError} and {@code hook}
     * must hold their default values (false and null respectively).
     * The test accesses the fields directly because the test class resides in the same package.
     */
    @Test
    void makeInstance_internalStateDefaults_correctInitialValues() {
        // GIVEN
        // (context can be null – the constructor does not validate it)
        ModelHandlerBase base = ShutdownHookModelHandler.makeInstance(null, mic);
        assertTrue(base instanceof ShutdownHookModelHandler);
        ShutdownHookModelHandler handler = (ShutdownHookModelHandler) base;
        // THEN
        assertFalse(handler.inError, "inError should be false after construction");
        assertNull(handler.hook, "hook should be null after construction");
    }

    /**
     * The original test suite expected a {@link NullPointerException} when the
     * context argument was {@code null}. According to the specification, the
     * constructor does **not** validate its arguments, therefore no exception
     * should be thrown. This test confirms the expected behaviour.
     */
    @Test
    void makeInstance_withNullContext_doesNotThrow() {
        // GIVEN
        Context nullContext = null;
        // WHEN / THEN
        assertDoesNotThrow(() -> {
            ModelHandlerBase handler = ShutdownHookModelHandler.makeInstance(nullContext, mic);
            assertNotNull(handler);
            assertTrue(handler instanceof ShutdownHookModelHandler);
        }, "makeInstance should accept a null Context without throwing");
    }

    /**
     * Verify that a {@code null} {@link ModelInterpretationContext} argument is also tolerated.
     */
    @Test
    void makeInstance_withNullMic_doesNotThrow() {
        // GIVEN
        ModelInterpretationContext nullMic = null;
        // WHEN / THEN
        assertDoesNotThrow(() -> {
            ModelHandlerBase handler = ShutdownHookModelHandler.makeInstance(mockContext, nullMic);
            assertNotNull(handler);
            assertTrue(handler instanceof ShutdownHookModelHandler);
        }, "makeInstance should accept a null ModelInterpretationContext without throwing");
    }

    /**
     * Verify that both arguments being {@code null} still results in a valid handler.
     */
    @Test
    void makeInstance_bothArgumentsNull_returnsHandler() {
        // WHEN / THEN
        assertDoesNotThrow(() -> {
            ModelHandlerBase handler = ShutdownHookModelHandler.makeInstance(null, null);
            assertNotNull(handler);
            assertTrue(handler instanceof ShutdownHookModelHandler);
        });
    }
}
