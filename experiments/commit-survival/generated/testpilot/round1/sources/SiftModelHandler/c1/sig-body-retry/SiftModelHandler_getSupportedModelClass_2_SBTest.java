package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

public class SiftModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Provide a concrete Context instance required by the SiftModelHandler constructor
        Context context = new ContextBase();

        // Create an instance of the handler (it is not abstract) using the required Context
        SiftModelHandler handler = new SiftModelHandler(context) {
            // no additional behaviour
        };

        // The method we want to test is protected, so we access it via reflection
        Method getSupportedModelClassMethod = SiftModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        getSupportedModelClassMethod.setAccessible(true);

        @SuppressWarnings("unchecked")
        Class<SiftModel> returnedClass = (Class<SiftModel>) getSupportedModelClassMethod.invoke(handler);

        // Verify that the returned class is exactly SiftModel.class
        assertEquals("SiftModelHandler#getSupportedModelClass() should return SiftModel.class",
                SiftModel.class, returnedClass);
    }
}
