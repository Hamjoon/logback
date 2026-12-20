package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ParamModelHandler_makeInstance_Test {

    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockMic;

    @Mock
    BeanDescriptionCache mockCache;

    @Mock
    Context // a non‑null Context mock
    mockValidContext;

    @Mock
    ModelInterpretationContext // a non‑null MIC mock
    mockValidMic;

    @Mock
    BeanDescriptionCache // first cache instance
    mockCache1;

    @Mock
    BeanDescriptionCache // second cache instance
    mockCache2;

    @BeforeEach
    void setupBeforeEach() {
        // The stub is only needed for the test that uses {@code mockMic},
        // therefore we make it lenient to avoid UnnecessaryStubbingException.
        lenient().when(mockMic.getBeanDescriptionCache()).thenReturn(mockCache);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions after each test to keep them isolated
        clearInvocations(mockContext, mockMic, mockCache);
    }

    /* --------------------------------------------------------------------- */
    private static Object getPrivateField(Object target, String fieldName) {
        Class<?> clazz = target.getClass();
        while (clazz != null) {
            try {
                Field f = clazz.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException e) {
                // try superclass
                clazz = clazz.getSuperclass();
            } catch (IllegalAccessException e) {
                fail("Unable to access private field '" + fieldName + "': " + e);
                // unreachable
                return null;
            }
        }
        fail("Unable to access private field '" + fieldName + "': field not found");
        // unreachable
        return null;
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> instanceProvider() {
        // Create fresh mock caches for the provider – they are only used as
        // return values for the mocked ModelInterpretationContext.
        BeanDescriptionCache cache1 = mock(BeanDescriptionCache.class);
        BeanDescriptionCache cache2 = mock(BeanDescriptionCache.class);
        return Stream.of(// 1. both non‑null, cache non‑null
        Arguments.of("validContext", "validMic", cache1, false, false, "instance with non‑null Context and non‑null cache"), // 2. null Context, cache non‑null
        Arguments.of(null, "validMic", cache1, false, false, "instance with null Context and non‑null cache"), // 3. non‑null Context, cache null
        Arguments.of("validContext", "micWithNullCache", null, false, false, "instance with non‑null Context and null cache"), // 4. null Context, cache null
        Arguments.of(null, "micWithNullCache", null, false, false, "instance with null Context and null cache"), // 5. ic returns a different cache on each call (should be called once)
        Arguments.of("validContext", "micReturningDifferentCaches", cache1, false, false, "instance holds the first cache returned"));
    }

    @Test
    void makeInstance_returnsParamModelHandlerWithProvidedDependencies() {
        // WHEN
        ModelHandlerBase result = ParamModelHandler.makeInstance(mockContext, mockMic);
        // THEN
        assertNotNull(result, "makeInstance should not return null");
        assertTrue(result instanceof ParamModelHandler, "Returned instance should be of type ParamModelHandler");
        // Verify that the Mic's bean description cache was accessed exactly once
        verify(mockMic, times(1)).getBeanDescriptionCache();
        // No further interaction with the cache is required for this test
    }

    @ParameterizedTest(name = "[{index}] {5}")
    @MethodSource("instanceProvider")
    void makeInstance_returnsExpectedInstance(String ctxLabel, String micLabel, BeanDescriptionCache cacheToReturn, boolean micThrowsRuntime, boolean micThrowsChecked, String description) {
        // -------------------------------------------------------------
        // Arrange – build the appropriate mocks for this scenario
        // -------------------------------------------------------------
        Context ctx = ("validContext".equals(ctxLabel)) ? mockValidContext : null;
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        if (micThrowsRuntime) {
            when(mic.getBeanDescriptionCache()).thenThrow(new RuntimeException("boom"));
        } else if (micThrowsChecked) {
            when(mic.getBeanDescriptionCache()).thenThrow(new RuntimeException("checked"));
        } else if ("micWithNullCache".equals(micLabel)) {
            when(mic.getBeanDescriptionCache()).thenReturn(null);
        } else if ("micReturningDifferentCaches".equals(micLabel)) {
            // Return a different cache on each invocation; the handler should call once.
            when(mic.getBeanDescriptionCache()).thenReturn(mockCache1, mockCache2);
        } else {
            // normal valid mic
            when(mic.getBeanDescriptionCache()).thenReturn(cacheToReturn);
        }
        // -------------------------------------------------------------
        // Act
        // -------------------------------------------------------------
        ModelHandlerBase result = ParamModelHandler.makeInstance(ctx, mic);
        // -------------------------------------------------------------
        // Assert – we must have an instance and the private fields must match
        // -------------------------------------------------------------
        assertNotNull(result, "Result must not be null");
        assertTrue(result instanceof ParamModelHandler, "Result should be a ParamModelHandler");
        // Verify that getBeanDescriptionCache() was called exactly once
        verify(mic, times(1)).getBeanDescriptionCache();
        // Use reflection to inspect the private fields (including inherited ones)
        Object actualCtx = getPrivateField(result, "context");
        Object actualCache = getPrivateField(result, "beanDescriptionCache");
        assertSame(ctx, actualCtx, "The Context field should match the supplied argument");
        assertSame(cacheToReturn, actualCache, "The BeanDescriptionCache field should match the cache returned by ic");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void makeInstance_nullModelInterpretationContext_throwsNPE() {
        // GIVEN a null ModelInterpretationContext
        ModelInterpretationContext mic = null;
        // WHEN/THEN
        assertThrows(NullPointerException.class, () -> ParamModelHandler.makeInstance(mockValidContext, mic), "Calling makeInstance with a null ModelInterpretationContext should throw NPE");
    }

    @Test
    void makeInstance_bothArgumentsNull_throwsNPE() {
        // BOTH arguments are null – the method dereferences ic first.
        assertThrows(NullPointerException.class, () -> ParamModelHandler.makeInstance(null, null), "Both arguments null should result in NPE");
    }

    @Test
    void makeInstance_icThrowsRuntimeException_propagates() {
        // GIVEN a MIC that throws a RuntimeException when asked for the cache
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.getBeanDescriptionCache()).thenThrow(new RuntimeException("boom"));
        // WHEN/THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ParamModelHandler.makeInstance(mockValidContext, mic), "RuntimeException from ic should propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void makeInstance_icThrowsCheckedException_propagatesAsRuntimeException() {
        // The method signature does not allow a checked exception, but we can
        // simulate an unexpected checked exception wrapped in RuntimeException.
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.getBeanDescriptionCache()).thenThrow(new RuntimeException(new Exception("checked")));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ParamModelHandler.makeInstance(mockValidContext, mic));
        assertTrue(ex.getCause() instanceof Exception);
        assertEquals("checked", ex.getCause().getMessage());
    }
}
