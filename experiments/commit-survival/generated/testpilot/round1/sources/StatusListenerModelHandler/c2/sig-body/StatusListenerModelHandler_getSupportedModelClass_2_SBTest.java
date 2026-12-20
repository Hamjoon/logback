package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusListenerModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create an instance of the handler under test
        StatusListenerModelHandler handler = new StatusListenerModelHandler();

        // Act: invoke the protected method via reflection (since it's protected)
        Class<?> resultClass = handler.getSupportedModelClass();

        // Assert: the returned class should be exactly StatusListenerModel.class
        assertEquals("The supported model class should be StatusListenerModel.class",
                     StatusListenerModel.class, resultClass);
    }
}
