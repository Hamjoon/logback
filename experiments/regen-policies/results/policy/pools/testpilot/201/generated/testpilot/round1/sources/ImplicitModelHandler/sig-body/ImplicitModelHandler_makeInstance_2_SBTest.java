package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ImplicitModelHandler_makeInstance_2_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        BeanDescriptionCache mockCache = Mockito.mock(BeanDescriptionCache.class);
        Mockito.when(mockMic.getBeanDescriptionCache()).thenReturn(mockCache);

        // Act: invoke the static factory method
        ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the handler is created and correctly wired
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of ImplicitModelHandler",
                handler instanceof ImplicitModelHandler);

        // Use reflection to verify that the internal fields hold the expected objects
        Field contextField = ImplicitModelHandler.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("Context field should be the mock passed in", mockContext, actualContext);

        Field cacheField = ImplicitModelHandler.class.getDeclaredField("beanDescriptionCache");
        cacheField.setAccessible(true);
        Object actualCache = cacheField.get(handler);
        assertSame("BeanDescriptionCache field should be the one returned by mic",
                mockCache, actualCache);
    }
}
