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
        // Arrange: create mocks and a real BeanDescriptionCache
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);
        // BeanDescriptionCache requires a Context in its constructor
        BeanDescriptionCache cache = new BeanDescriptionCache(mockContext);
        Mockito.when(mockIC.getBeanDescriptionCache()).thenReturn(cache);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ParamModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the returned handler is a ParamModelHandler
        assertTrue("Handler should be an instance of ParamModelHandler",
                handler instanceof ParamModelHandler);

        // Use reflection to verify that the internal fields were set correctly
        // ParamModelHandler has a private field 'context' (declared in its superclass ModelHandlerBase)
        Field contextField = ModelHandlerBase.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("Context field should be the mock passed to makeInstance", mockContext, actualContext);

        // ParamModelHandler stores the BeanDescriptionCache in a private field named 'beanDescriptionCache'
        Field cacheField = ParamModelHandler.class.getDeclaredField("beanDescriptionCache");
        cacheField.setAccessible(true);
        Object actualCache = cacheField.get(handler);
        assertSame("BeanDescriptionCache field should be the one returned by ModelInterpretationContext",
                cache, actualCache);
    }
}
