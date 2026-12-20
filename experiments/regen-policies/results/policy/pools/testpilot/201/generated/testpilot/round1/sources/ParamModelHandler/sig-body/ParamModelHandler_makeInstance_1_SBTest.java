package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ParamModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);
        BeanDescriptionCache mockCache = Mockito.mock(BeanDescriptionCache.class);
        Mockito.when(mockIC.getBeanDescriptionCache()).thenReturn(mockCache);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ParamModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the returned handler is a ParamModelHandler
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of ParamModelHandler",
                handler instanceof ParamModelHandler);

        // Use reflection to verify that the constructor arguments were stored correctly
        Class<?> clazz = handler.getClass();

        Field contextField = clazz.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("Context field should contain the supplied Context mock", mockContext, actualContext);

        Field cacheField = clazz.getDeclaredField("beanDescriptionCache");
        cacheField.setAccessible(true);
        Object actualCache = cacheField.get(handler);
        assertSame("BeanDescriptionCache field should contain the cache from ModelInterpretationContext",
                mockCache, actualCache);
    }
}
