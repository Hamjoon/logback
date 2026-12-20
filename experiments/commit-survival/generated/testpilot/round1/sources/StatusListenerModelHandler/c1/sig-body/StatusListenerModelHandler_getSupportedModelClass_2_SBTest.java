package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusListenerModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create an instance of the handler under test
        StatusListenerModelHandler handler = new StatusListenerModelHandler();

        // Act: invoke the protected method (it is visible to the test because it is in the same package)
        Class<StatusListenerModel> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class should be exactly StatusListenerModel.class
        assertEquals("The supported model class should be StatusListenerModel.class",
                     StatusListenerModel.class, supportedClass);
    }
}
