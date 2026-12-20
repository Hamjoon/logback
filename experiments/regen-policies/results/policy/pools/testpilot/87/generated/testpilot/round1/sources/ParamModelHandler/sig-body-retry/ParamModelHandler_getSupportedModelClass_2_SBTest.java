package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.spi.BeanDescription;
import ch.qos.logback.core.spi.BeanDescriptionCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class ParamModelHandler_getSupportedModelClass_2_SBTest {

    /**
     * Minimal {@link BeanDescriptionCache} implementation required for constructing
     * {@link ParamModelHandler}. All methods are no‑ops because the test does not
     * depend on any caching behaviour.
     */
    private static class SimpleBeanDescriptionCache implements BeanDescriptionCache {
        @Override
        public BeanDescription getBeanDescription(Class<?> clazz) {
            return null;
        }

        @Override
        public void putBeanDescription(Class<?> clazz, BeanDescription beanDescription) {
            // no‑op
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create an instance of the handler under test.
        Context context = new ContextBase();
        BeanDescriptionCache cache = new SimpleBeanDescriptionCache();
        ParamModelHandler handler = new ParamModelHandler(context, cache);

        // Act: invoke the protected method via reflection because it is not public.
        Class<?> resultClass = null;
        try {
            java.lang.reflect.Method method = ParamModelHandler.class
                    .getDeclaredMethod("getSupportedModelClass");
            method.setAccessible(true);
            resultClass = (Class<?>) method.invoke(handler);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        // Assert: the returned class must be ParamModel.class
        assertEquals("ParamModelHandler should support ParamModel class",
                ParamModel.class, resultClass);
    }
}
