package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class StatusListenerModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a Context required by the handler's constructor
        ContextBase context = new ContextBase();

        // Act: instantiate the handler with the context and invoke the protected method
        StatusListenerModelHandler handler = new StatusListenerModelHandler(context);
        Class<StatusListenerModel> result = handler.getSupportedModelClass();

        // Assert: the returned class should be StatusListenerModel.class
        assertEquals(StatusListenerModel.class, result);
    }
}
