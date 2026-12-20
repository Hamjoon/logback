package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class InsertFromJNDIModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Create an instance of the handler. The default constructor is public in the
        // Logback source; if it were not, reflection could be used to instantiate it.
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler();

        // The method we want to test is protected, so we obtain it via reflection.
        Method getSupportedModelClassMethod = InsertFromJNDIModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        getSupportedModelClassMethod.setAccessible(true);

        // Invoke the method and capture the result.
        @SuppressWarnings("unchecked")
        Class<InsertFromJNDIModel> result =
                (Class<InsertFromJNDIModel>) getSupportedModelClassMethod.invoke(handler);

        // Verify that the returned class is exactly InsertFromJNDIModel.class.
        assertEquals("The supported model class should be InsertFromJNDIModel.class",
                InsertFromJNDIModel.class, result);
    }
}
