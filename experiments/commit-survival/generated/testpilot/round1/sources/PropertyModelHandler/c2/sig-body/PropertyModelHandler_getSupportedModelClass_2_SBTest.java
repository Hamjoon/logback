package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create an instance of the handler under test
        PropertyModelHandler handler = new PropertyModelHandler();

        // Act: invoke the protected method via reflection (since it's protected)
        Class<?> resultClass = handler.getSupportedModelClass();

        // Assert: the returned class must be PropertyModel.class
        assertEquals("The supported model class should be PropertyModel.class",
                     PropertyModel.class, resultClass);
    }
}
