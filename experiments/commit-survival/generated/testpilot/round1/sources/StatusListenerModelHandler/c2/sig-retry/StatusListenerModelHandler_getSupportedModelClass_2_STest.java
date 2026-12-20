package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class StatusListenerModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // Provide a minimal Context implementation required by the handler's constructor
        Context context = new ContextBase();

        // Create a minimal concrete subclass of the abstract StatusListenerModelHandler
        StatusListenerModelHandler handler = new StatusListenerModelHandler(context) {
            @Override
            public void handle(Model model, Context ctx) {
                // No‑op for testing
            }

            @Override
            public StatusListenerModel buildModel() {
                // Return a simple instance; its content is irrelevant for this test
                return new StatusListenerModel();
            }
        };

        // Invoke the protected method (accessible because we are in the same package)
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Verify that the returned class is exactly StatusListenerModel.class
        assertEquals("The supported model class should be StatusListenerModel",
                StatusListenerModel.class, supportedClass);
    }
}
