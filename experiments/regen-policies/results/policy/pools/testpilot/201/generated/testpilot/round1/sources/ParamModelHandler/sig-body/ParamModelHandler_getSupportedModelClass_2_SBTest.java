package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.ParamModelHandler;
import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create an instance of the handler under test
        ParamModelHandler handler = new ParamModelHandler();

        // Act: invoke the protected method via the public API (it is protected but
        // accessible within the same package, which this test class shares)
        Class<ParamModel> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be exactly ParamModel.class
        assertEquals("ParamModelHandler should support ParamModel class",
                     ParamModel.class, supportedClass);
    }
}
