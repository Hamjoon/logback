package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

public class PropertyModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Obtain the protected method via reflection
        Method method = PropertyModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);

        // Create a suitable Context instance required by the handler's constructor
        Context context = new ContextBase();

        // Create an instance of the handler using the Context constructor
        PropertyModelHandler handler = new PropertyModelHandler(context);

        // Invoke the method and capture the result
        @SuppressWarnings("unchecked")
        Class<PropertyModel> result = (Class<PropertyModel>) method.invoke(handler);

        // Verify that the returned class is exactly PropertyModel.class
        assertEquals(PropertyModel.class, result);
    }
}
