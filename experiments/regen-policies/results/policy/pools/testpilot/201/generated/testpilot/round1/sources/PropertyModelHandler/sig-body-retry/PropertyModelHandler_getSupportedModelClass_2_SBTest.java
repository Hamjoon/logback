package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class PropertyModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Arrange: create a minimal Context implementation required by the handler
        Context context = new ContextBase();
        PropertyModelHandler handler = new PropertyModelHandler(context);

        // Act: invoke the protected method via reflection
        Method getSupportedModelClassMethod = PropertyModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        getSupportedModelClassMethod.setAccessible(true);
        Class<?> supportedClass = (Class<?>) getSupportedModelClassMethod.invoke(handler);

        // Assert: the returned class should be PropertyModel.class
        assertEquals("The supported model class should be PropertyModel.class",
                PropertyModel.class, supportedClass);
    }
}
