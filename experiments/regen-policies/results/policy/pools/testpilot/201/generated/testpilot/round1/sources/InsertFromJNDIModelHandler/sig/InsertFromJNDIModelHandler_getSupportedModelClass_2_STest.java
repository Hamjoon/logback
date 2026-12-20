package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class InsertFromJNDIModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // Create an (anonymous) concrete instance of the handler.
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler() {
            // No additional behaviour required.
        };

        // Invoke the protected method (accessible because the test resides in the same package).
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Verify that the returned class is exactly InsertFromJNDIModel.class
        assertEquals("The supported model class should be InsertFromJNDIModel",
                InsertFromJNDIModel.class, supportedClass);
    }
}
