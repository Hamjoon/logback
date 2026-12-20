package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class StatusListenerModelHandler_getSupportedModelClass_2_STest {

    // Minimal concrete subclass to allow instantiation.
    private static class DummyHandler extends StatusListenerModelHandler {
        @Override
        public void handleModel(StatusListenerModel model, Context context) {
            // no‑op for testing
        }

        @Override
        public StatusListenerModel buildModel(Model parentModel, Context context) {
            return null; // not used in this test
        }
    }

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Arrange: create an instance of the concrete handler
        DummyHandler handler = new DummyHandler();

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
