package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImplicitModelHandler_getSupportedModelClass_1_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Create an anonymous concrete subclass of the (possibly abstract) ImplicitModelHandler
        ImplicitModelHandler handler = new ImplicitModelHandler() {
            // No additional implementation needed for this test
        };

        // Invoke the protected method (accessible because the test class is in the same package)
        Class<? extends ImplicitModel> supportedClass = handler.getSupportedModelClass();

        // Verify that the returned class is exactly ImplicitModel.class
        assertEquals("The supported model class should be ImplicitModel.class",
                     ImplicitModel.class, supportedClass);
    }
}
