package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class StatusListenerModelHandler_getSupportedModelClass_2_STest {

    /**
     * Minimal concrete subclass of {@link StatusListenerModelHandler}.
     * The only purpose is to provide a concrete instance that can be used
     * to invoke the protected {@code getSupportedModelClass()} method via reflection.
     */
    private static class DummyHandler extends StatusListenerModelHandler {

        DummyHandler(Context context) {
            super(context);
        }

        @Override
        public void handleModel(StatusListenerModel model, Context context) {
            // No‑op – not needed for this test
        }

        @Override
        public StatusListenerModel buildModel(Model parentModel, Context context) {
            // Not used in this test
            return null;
        }
    }

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Arrange: create a concrete handler instance with a simple Context implementation
        Context dummyContext = new ContextBase();
        DummyHandler handler = new DummyHandler(dummyContext);

        // Act: invoke the protected method via reflection
        Method method = StatusListenerModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        Class<?> supportedClass = (Class<?>) method.invoke(handler);

        // Assert: the returned class should be StatusListenerModel.class
        assertEquals("The supported model class should be StatusListenerModel",
                StatusListenerModel.class, supportedClass);
    }
}
