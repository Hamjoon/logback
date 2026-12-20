package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class StatusListenerModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a minimal Context instance required by the handler's constructor
        ContextBase context = new ContextBase();
        StatusListenerModelHandler handler = new StatusListenerModelHandler(context);

        // Act: invoke the protected method (visible because the test resides in the same package)
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class should be exactly StatusListenerModel.class
        assertEquals("The supported model class should be StatusListenerModel.class",
                     StatusListenerModel.class, supportedClass);
    }
}
