package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class ShutdownHookModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create an instance of the handler with a minimal Context implementation
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(new ContextBase());

        // Act: invoke the protected method (accessible because the test is in the same package)
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class should be ShutdownHookModel.class
        assertEquals("The supported model class should be ShutdownHookModel.class",
                     ShutdownHookModel.class, supportedClass);
    }
}
