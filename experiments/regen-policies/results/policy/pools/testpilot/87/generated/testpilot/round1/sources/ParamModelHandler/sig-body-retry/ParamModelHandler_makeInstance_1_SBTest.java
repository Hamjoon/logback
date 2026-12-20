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
        // Arrange – create a mock Context and a mock ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Use a real BeanDescriptionCache (the handler only stores the reference)
        BeanDescriptionCache cache = new BeanDescriptionCache(mockContext);
        Mockito.when(mockMic.getBeanDescriptionCache()).thenReturn(cache);

        // Act – invoke the static factory method
        ModelHandlerBase handler = ParamModelHandler.makeInstance(mockContext, mockMic);

        // Assert – the returned object must be a ParamModelHandler
        assertTrue("Handler should be an instance of ParamModelHandler",
                handler instanceof ParamModelHandler);
        ParamModelHandler paramHandler = (ParamModelHandler) handler;

        // Use reflection to verify that the internal fields were set correctly.
        // The actual field names are not part of the public API, so we locate them by type.
        Field contextField = null;
        Field cacheField = null;
        for (Field f : ParamModelHandler.class.getDeclaredFields()) {
            if (Context.class.isAssignableFrom(f.getType())) {
                contextField = f;
            } else if (BeanDescriptionCache.class.isAssignableFrom(f.getType())) {
                cacheField = f;
            }
        }

        assertNotNull("ParamModelHandler should have a Context field", contextField);
        assertNotNull("ParamModelHandler should have a BeanDescriptionCache field", cacheField);

        contextField.setAccessible(true);
        cacheField.setAccessible(true);

        assertSame("Context field should contain the supplied Context",
                mockContext, contextField.get(paramHandler));
        assertSame("BeanDescriptionCache field should contain the cache from ModelInterpretationContext",
                cache, cacheField.get(paramHandler));
    }
}
