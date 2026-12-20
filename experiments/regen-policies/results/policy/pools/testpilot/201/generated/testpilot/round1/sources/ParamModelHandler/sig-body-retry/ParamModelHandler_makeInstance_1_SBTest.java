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

    /**
     * Retrieves a {@link Field} with the given {@code name} from the supplied {@code clazz}
     * or any of its super‑classes. This is needed because the fields we want to inspect
     * (e.g. {@code context}) are declared in a superclass of {@link ParamModelHandler}.
     */
    private static Field getFieldFromHierarchy(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                Field f = current.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                // try the superclass
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz.getName());
    }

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

        // The 'context' field lives in a superclass (ModelHandlerBase), so we search the hierarchy.
        Field contextField = getFieldFromHierarchy(clazz, "context");
        Object actualContext = contextField.get(handler);
        assertSame("Context field should contain the supplied Context mock", mockContext, actualContext);

        // The beanDescriptionCache field is declared directly in ParamModelHandler.
        Field cacheField = getFieldFromHierarchy(clazz, "beanDescriptionCache");
        Object actualCache = cacheField.get(handler);
        assertSame("BeanDescriptionCache field should contain the cache from ModelInterpretationContext",
                mockCache, actualCache);
    }
}
