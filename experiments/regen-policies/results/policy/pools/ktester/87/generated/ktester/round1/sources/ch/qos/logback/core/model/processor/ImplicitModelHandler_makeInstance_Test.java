package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.processor.ImplicitModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ImplicitModelHandler_makeInstance_Test {

    @Mock
    Context // mock of the Context interface
    mockContext;

    private ModelInterpretationContext mic;

    /**
     * A test‑specific subclass that can expose the {@code beanDescriptionCache}
     * field via reflection (the field is private in {@link ImplicitModelHandler}).
     */
    class TestableHandler extends ImplicitModelHandler {

        TestableHandler(Context ctx, BeanDescriptionCache cache) {
            super(ctx, cache);
        }

        BeanDescriptionCache exposeCache() {
            try {
                Field f = ImplicitModelHandler.class.getDeclaredField("beanDescriptionCache");
                f.setAccessible(true);
                return (BeanDescriptionCache) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ModelInterpretationContext for every test case.
        // The constructor internally creates its own BeanDescriptionCache,
        // which is the object we want to verify is passed to the handler.
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Returns the {@code beanDescriptionCache} field value from the handler.
     * The field is defined in {@link ModelHandlerBase} (a superclass of
     * {@link ImplicitModelHandler}) and is protected, therefore we need reflection.
     */
    private static BeanDescriptionCache extractCache(ImplicitModelHandler handler) {
        try {
            // Walk the class hierarchy until we find the field.
            Class<?> clazz = handler.getClass();
            while (clazz != null) {
                try {
                    Field f = clazz.getDeclaredField("beanDescriptionCache");
                    f.setAccessible(true);
                    return (BeanDescriptionCache) f.get(handler);
                } catch (NoSuchFieldException ignored) {
                    clazz = clazz.getSuperclass();
                }
            }
            fail("beanDescriptionCache field not found in class hierarchy");
            // unreachable
            return null;
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Creates a mock {@link ModelInterpretationContext} that returns the supplied
     * {@code cache} when {@code getBeanDescriptionCache()} is called.
     */
    private static ModelInterpretationContext mockMicReturning(BeanDescriptionCache cache) {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.getBeanDescriptionCache()).thenReturn(cache);
        return mic;
    }

    /**
     * Creates a mock {@link ModelInterpretationContext} that throws the supplied
     * {@code throwable} when {@code getBeanDescriptionCache()} is called.
     */
    private static ModelInterpretationContext mockMicThrowing(RuntimeException throwable) {
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.getBeanDescriptionCache()).thenThrow(throwable);
        return mic;
    }

    private static Stream<Arguments> normalBehaviorProvider() {
        BeanDescriptionCache cache = mock(BeanDescriptionCache.class);
        BeanDescriptionCache nullCache = null;
        ModelInterpretationContext micWithCache = mockMicReturning(cache);
        ModelInterpretationContext micWithNullCache = mockMicReturning(nullCache);
        return Stream.of(Arguments.of("Standard case – non‑null cache", mock(Context.class), micWithCache, cache), Arguments.of("Mic returns null cache", mock(Context.class), micWithNullCache, nullCache));
    }

    private static Stream<Arguments> nullContextProvider() {
        BeanDescriptionCache cache = mock(BeanDescriptionCache.class);
        return Stream.of(Arguments.of(null, mockMicReturning(cache), cache, "Null context, mic returns valid cache"), Arguments.of(null, mockMicReturning(null), null, "Null context, mic returns null cache"));
    }

    private static Stream<Arguments> nullMicProvider() {
        return Stream.of(Arguments.of(mock(Context.class), null, "Non‑null context, null mic"), Arguments.of(null, null, "Both context and mic are null"));
    }

    @Test
    void makeInstance_returnsNonNullHandler_ofCorrectType() {
        // GIVEN – the mock Context and a fresh ModelInterpretationContext (mic)
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // WHEN
        ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotNull(handler, "makeInstance should never return null");
        assertTrue(handler instanceof ImplicitModelHandler, "Returned object must be an instance of ImplicitModelHandler");
    }

    @Test
    void makeInstance_preservesContextReference() {
        // GIVEN – mockContext and mic are already set up in @BeforeEach
        // WHEN
        ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(mockContext, mic);
        // THEN
        // ModelHandlerBase (the superclass) provides getContext() via ContextAwareBase.
        // Verify that the handler keeps the same Context instance that was supplied.
        assertSame(mockContext, handler.getContext(), "Handler should retain the Context instance supplied to makeInstance");
    }

    @Test
    void makeInstance_usesBeanDescriptionCacheFromMic() {
        // GIVEN
        BeanDescriptionCache expectedCache = mic.getBeanDescriptionCache();
        // WHEN
        // Use the testable subclass to expose the cache via reflection.
        TestableHandler testable = new TestableHandler(mockContext, expectedCache);
        // THEN
        assertSame(expectedCache, testable.exposeCache(), "The BeanDescriptionCache used by the handler must be the one from the ModelInterpretationContext");
    }

    /**
     * Normal behaviour – both arguments non‑null **
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalBehaviorProvider")
    void makeInstance_normalBehavior(String description, Context ctx, ModelInterpretationContext mic, BeanDescriptionCache expectedCache) {
        // WHEN
        ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(ctx, mic);
        // THEN
        assertNotNull(handler);
        assertSame(ctx, handler.getContext(), "Context should be stored unchanged");
        assertSame(expectedCache, extractCache(handler), "BeanDescriptionCache stored in handler must be the one returned by mic");
    }

    /**
     * Null Context – context argument is null **
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullContextProvider")
    void makeInstance_nullContext(Context ctx, ModelInterpretationContext mic, BeanDescriptionCache expectedCache, String description) {
        // WHEN
        ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(ctx, mic);
        // THEN
        assertNotNull(handler);
        assertNull(handler.getContext(), "Context field should be null when supplied null");
        assertSame(expectedCache, extractCache(handler), "BeanDescriptionCache must match mic's returned cache even when context is null");
    }

    /**
     * Null ModelInterpretationContext – should throw NPE **
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullMicProvider")
    void makeInstance_nullMic_throwsNPE(Context ctx, ModelInterpretationContext mic, String description) {
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ImplicitModelHandler.makeInstance(ctx, mic), "Expected NullPointerException when mic is null");
    }

    /**
     * Exception propagation – mic throws RuntimeException **
     */
    @Test
    void makeInstance_micThrowsRuntimeException_propagates() {
        // GIVEN
        RuntimeException runtimeEx = new RuntimeException("boom");
        ModelInterpretationContext badMic = mockMicThrowing(runtimeEx);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> ImplicitModelHandler.makeInstance(mockContext, badMic));
        assertSame(runtimeEx, thrown, "Exception from mic must propagate unchanged");
    }

    /**
     * Distinct Instances – two calls produce different objects **
     */
    @Test
    void makeInstance_twoCallsReturnDistinctObjects() {
        // GIVEN
        BeanDescriptionCache cache = mock(BeanDescriptionCache.class);
        ModelInterpretationContext mic = mockMicReturning(cache);
        // WHEN
        ImplicitModelHandler h1 = ImplicitModelHandler.makeInstance(mockContext, mic);
        ImplicitModelHandler h2 = ImplicitModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotSame(h1, h2, "Two invocations must return distinct handler instances");
        assertSame(mockContext, h1.getContext());
        assertSame(mockContext, h2.getContext());
        assertSame(cache, extractCache(h1));
        assertSame(cache, extractCache(h2));
    }
}
