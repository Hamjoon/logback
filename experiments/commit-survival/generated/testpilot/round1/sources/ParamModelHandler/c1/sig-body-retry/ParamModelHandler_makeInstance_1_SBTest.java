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
        // Arrange: create a mock Context and a BeanDescriptionCache using that context
        Context mockContext = Mockito.mock(Context.class);
        BeanDescriptionCache cache = new BeanDescriptionCache(mockContext);

        // Mock ModelInterpretationContext to return the cache
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mockIC.getBeanDescriptionCache()).thenReturn(cache);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ParamModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the returned handler is a ParamModelHandler
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of ParamModelHandler",
                handler instanceof ParamModelHandler);

        // Use reflection to verify that the internal fields are correctly set
        // 1. Verify the 'context' field (declared in the superclass ModelHandlerBase)
        Field contextField = ModelHandlerBase.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("Context field should be the mock context passed in", mockContext, actualContext);

        // 2. Verify the 'beanDescriptionCache' field (declared in ParamModelHandler)
        Field cacheField = ParamModelHandler.class.getDeclaredField("beanDescriptionCache");
        cacheField.setAccessible(true);
        Object actualCache = cacheField.get(handler);
        assertSame("BeanDescriptionCache field should be the cache returned by the IC",
                cache, actualCache);
    }
}
