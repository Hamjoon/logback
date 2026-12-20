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
import java.lang.reflect.Field;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class ParamModelHandler_makeInstance_Test {

    @Mock
    Context // mock for the Context argument
    mockContext;

    @Mock
    ModelInterpretationContext // mock for the ModelInterpretationContext argument
    mockMic;

    @Mock
    BeanDescriptionCache // mock that will be returned by mockMic
    mockCache;

    /**
     * A simple concrete implementation of {@link Context} used to verify that
     * a non‑mock implementation is stored unchanged.
     */
    static class CustomContext extends ContextBase {
        // No additional behavior needed for the test.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Configure the MIC mock to return the BeanDescriptionCache mock
        when(mockMic.getBeanDescriptionCache()).thenReturn(mockCache);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions happened with the mocks.
        verifyNoMoreInteractions(mockContext, mockMic, mockCache);
    }

    /**
     * Helper that reads a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    void makeInstance_returnsParamModelHandler_andUsesBeanDescriptionCache() {
        // WHEN
        ModelHandlerBase handler = ParamModelHandler.makeInstance(mockContext, mockMic);
        // THEN
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof ParamModelHandler, "Returned handler should be an instance of ParamModelHandler");
        // Verify that the MIC was asked for its BeanDescriptionCache exactly once
        verify(mockMic, times(1)).getBeanDescriptionCache();
        // Verify that the internal fields are correctly set
        try {
            Object ctxField = getPrivateField(handler, "context");
            Object cacheField = getPrivateField(handler, "beanDescriptionCache");
            assertSame(mockContext, ctxField, "Internal context field should be the supplied mock Context");
            assertSame(mockCache, cacheField, "Internal beanDescriptionCache field should be the cache returned by MIC");
        } catch (NoSuchFieldException e) {
            fail("Expected private fields 'context' and 'beanDescriptionCache' were not found", e);
        } catch (Exception e) {
            fail("Unexpected reflection exception", e);
        }
    }

    @Test
    void makeInstance_throwsNullPointerException_whenMicIsNull() {
        // GIVEN a null ModelInterpretationContext
        ModelInterpretationContext nullMic = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ParamModelHandler.makeInstance(mockContext, nullMic), "Calling makeInstance with a null ModelInterpretationContext should throw NPE");
    }

    @Test
    void makeInstance_throwsNullPointerException_whenContextIsNull() {
        // GIVEN a null Context
        Context nullContext = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ParamModelHandler.makeInstance(nullContext, mockMic), "Calling makeInstance with a null Context should throw NPE");
    }

    @Test
    void makeInstance_allowsNullBeanDescriptionCache() throws Exception {
        // Arrange: MIC returns null for the cache
        when(mockMic.getBeanDescriptionCache()).thenReturn(null);
        // WHEN
        ModelHandlerBase handler = ParamModelHandler.makeInstance(mockContext, mockMic);
        // THEN
        assertNotNull(handler, "Handler should still be created even when BeanDescriptionCache is null");
        assertTrue(handler instanceof ParamModelHandler);
        // Verify internal fields
        Object ctxField = getPrivateField(handler, "context");
        Object cacheField = getPrivateField(handler, "beanDescriptionCache");
        assertSame(mockContext, ctxField, "Context field must be the supplied mock Context");
        assertNull(cacheField, "beanDescriptionCache field should be null when MIC returns null");
    }

    @Test
    void makeInstance_propagatesExceptionFromMic() {
        // Arrange: MIC throws a RuntimeException when asked for the cache
        RuntimeException boom = new RuntimeException("boom");
        when(mockMic.getBeanDescriptionCache()).thenThrow(boom);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> ParamModelHandler.makeInstance(mockContext, mockMic), "Exception from ModelInterpretationContext should propagate");
        assertSame(boom, thrown, "The thrown exception should be the same instance as the one from MIC");
        assertEquals("boom", thrown.getMessage());
    }

    @Test
    void makeInstance_multipleInvocationsProduceDistinctInstances() throws Exception {
        // First invocation
        ModelHandlerBase first = ParamModelHandler.makeInstance(mockContext, mockMic);
        // Second invocation
        ModelHandlerBase second = ParamModelHandler.makeInstance(mockContext, mockMic);
        assertNotSame(first, second, "Two calls should return distinct handler instances");
        // Both should hold the same context and cache instances
        Object firstCtx = getPrivateField(first, "context");
        Object secondCtx = getPrivateField(second, "context");
        Object firstCache = getPrivateField(first, "beanDescriptionCache");
        Object secondCache = getPrivateField(second, "beanDescriptionCache");
        assertSame(mockContext, firstCtx, "First handler's context should be the supplied mock");
        assertSame(mockContext, secondCtx, "Second handler's context should be the supplied mock");
        assertSame(mockCache, firstCache, "First handler's cache should be the supplied mock cache");
        assertSame(mockCache, secondCache, "Second handler's cache should be the supplied mock cache");
    }

    @Test
    void makeInstance_storesConcreteContextImplementation() throws Exception {
        // Use a real (non‑mock) Context implementation
        CustomContext customContext = new CustomContext();
        // WHEN
        ModelHandlerBase handler = ParamModelHandler.makeInstance(customContext, mockMic);
        // THEN
        assertNotNull(handler);
        assertTrue(handler instanceof ParamModelHandler);
        // Verify that the internal context field references the exact instance we passed
        Object ctxField = getPrivateField(handler, "context");
        assertSame(customContext, ctxField, "The handler should store the concrete Context implementation unchanged");
    }
}
