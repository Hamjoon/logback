package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.SiftModelHandler;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

public class SiftModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Create an instance of the handler (it is not abstract)
        SiftModelHandler handler = new SiftModelHandler() {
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
