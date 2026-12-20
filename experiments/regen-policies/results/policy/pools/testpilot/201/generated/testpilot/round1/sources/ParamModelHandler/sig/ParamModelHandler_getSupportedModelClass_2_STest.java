package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.ParamModelHandler;
import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create an instance of the handler
        ParamModelHandler handler = new ParamModelHandler();

        // Act: invoke the protected method (accessible because the test class is in the same package)
        Class<ParamModel> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be exactly ParamModel.class
        assertEquals("The supported model class should be ParamModel.class", ParamModel.class, supportedClass);
        // Additionally, verify that the class is assignable from ParamModel (redundant but explicit)
        assertTrue("Supported class should be assignable from ParamModel", ParamModel.class.isAssignableFrom(supportedClass));
    }
}
