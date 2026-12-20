package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusListenerModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a Context (required by the handler's constructor)
        ContextBase context = new ContextBase();

        // Create the handler instance with the required Context argument
        StatusListenerModelHandler handler = new StatusListenerModelHandler(context);

        // Act: invoke the protected method (accessible because the test is in the same package)
        Class<?> resultClass = handler.getSupportedModelClass();

        // Assert: the returned class should be exactly StatusListenerModel.class
        assertEquals("The supported model class should be StatusListenerModel.class",
                     StatusListenerModel.class, resultClass);
    }
}
