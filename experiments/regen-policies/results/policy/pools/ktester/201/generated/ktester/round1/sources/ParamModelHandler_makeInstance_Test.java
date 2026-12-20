package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class ParamModelHandler_makeInstance_Test {

    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockMic;

    @Mock
    BeanDescriptionCache mockCache;

    @BeforeEach
    void setupBeforeEach() {
        // Stub the ModelInterpretationContext to return the mocked BeanDescriptionCache.
        when(mockMic.getBeanDescriptionCache()).thenReturn(mockCache);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep each test isolated.
        reset(mockContext, mockMic, mockCache);
    }

    static Stream<Context> customContextProvider() {
        // 1) the regular mock (already covered by the simple test, but kept for completeness)
        Context mock = mock(Context.class);
        // 2) a minimal concrete subclass of Context – ContextBase is a ready‑made concrete implementation
        Context subclass = new ContextBase();
        return Stream.of(mock, subclass);
    }

    /**
     * Extracts the {@link BeanDescriptionCache} field from a {@link ParamModelHandler}
     * instance using reflection. The exact field name is not part of the public API,
     * therefore we locate the first field of the expected type.
     *
     * @param handler the handler returned by {@code makeInstance}
     * @return the cached BeanDescriptionCache (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static BeanDescriptionCache extractCacheFromHandler(ModelHandlerBase handler) throws Exception {
        Field[] fields = handler.getClass().getDeclaredFields();
        for (Field f : fields) {
            if (BeanDescriptionCache.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return (BeanDescriptionCache) f.get(handler);
            }
        }
        fail("ParamModelHandler does not contain a BeanDescriptionCache field");
        // unreachable
        return null;
    }

    @Test
    void makeInstance_returnsParamModelHandlerInstance() {
        // GIVEN – the mocks are prepared in @BeforeEach
        // WHEN
        ModelHandlerBase handler = ParamModelHandler.makeInstance(mockContext, mockMic);
        // THEN
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof ParamModelHandler, "Returned handler should be an instance of ParamModelHandler");
        // Verify that the ModelInterpretationContext was queried for its cache exactly once.
        verify(mockMic, times(1)).getBeanDescriptionCache();
        // No further interactions are required for this simple factory method.
    }

    /**
     * Demonstrates that any concrete {@link Context} implementation works.
     * The test uses a simple anonymous subclass that does not add behaviour.
     */
    @ParameterizedTest
    @MethodSource("customContextProvider")
    void makeInstance_withVariousContexts_returnsHandler(Context customContext) {
        // GIVEN – a custom (non‑mock) Context implementation
        // WHEN
        ModelHandlerBase handler = ParamModelHandler.makeInstance(customContext, mockMic);
        // THEN
        assertNotNull(handler);
        assertTrue(handler instanceof ParamModelHandler);
    }

    @Test
    void makeInstance_nullContext_throwsNullPointerException() {
        // GIVEN a null Context
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ParamModelHandler.makeInstance(null, mockMic), "Passing a null Context should result in NullPointerException");
    }

    @Test
    void makeInstance_nullModelInterpretationContext_throwsNullPointerException() {
        // GIVEN a null ModelInterpretationContext
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ParamModelHandler.makeInstance(mockContext, null), "Passing a null ModelInterpretationContext should result in NullPointerException");
    }

    @Test
    void makeInstance_icReturnsNullCache_handlerHasNullCache() throws Exception {
        // GIVEN a MIC that returns null for the cache
        when(mockMic.getBeanDescriptionCache()).thenReturn(null);
        // WHEN
        ModelHandlerBase handler = ParamModelHandler.makeInstance(mockContext, mockMic);
        assertNotNull(handler, "Handler should still be created even if cache is null");
        assertTrue(handler instanceof ParamModelHandler);
        // THEN – use reflection to verify the internal cache field is null
        BeanDescriptionCache internalCache = extractCacheFromHandler(handler);
        assertNull(internalCache, "Internal BeanDescriptionCache field should be null");
    }

    @Test
    void makeInstance_icThrowsRuntimeException_exceptionPropagated() {
        // GIVEN a MIC that throws when asked for the cache
        RuntimeException boom = new RuntimeException("boom");
        when(mockMic.getBeanDescriptionCache()).thenThrow(boom);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> ParamModelHandler.makeInstance(mockContext, mockMic), "Exception from ic.getBeanDescriptionCache() should be propagated");
        assertSame(boom, thrown, "The same exception instance should be propagated");
    }
}
