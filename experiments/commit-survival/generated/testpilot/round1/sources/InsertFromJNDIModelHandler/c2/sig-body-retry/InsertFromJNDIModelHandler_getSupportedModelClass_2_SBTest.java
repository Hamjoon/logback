package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class InsertFromJNDIModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // InsertFromJNDIModelHandler requires a Context in its constructor.
        // ContextBase is a concrete implementation of the Context interface provided by Logback.
        Context context = new ContextBase();
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(context);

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
