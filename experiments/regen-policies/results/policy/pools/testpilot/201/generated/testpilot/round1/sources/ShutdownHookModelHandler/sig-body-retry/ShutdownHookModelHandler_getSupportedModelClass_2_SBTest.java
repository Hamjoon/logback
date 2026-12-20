package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class ShutdownHookModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a minimal Context required by the handler's constructor
        ContextBase context = new ContextBase();
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(context);

        // Act: invoke the protected method (accessible because the test is in the same package)
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be ShutdownHookModel.class
        assertEquals("The supported model class should be ShutdownHookModel.class",
                     ShutdownHookModel.class, supportedClass);
    }
}
