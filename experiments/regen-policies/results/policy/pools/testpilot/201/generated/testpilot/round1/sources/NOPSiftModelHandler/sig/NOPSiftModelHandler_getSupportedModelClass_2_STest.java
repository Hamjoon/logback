package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Test for {@link NOPSiftModelHandler#getSupportedModelClass()}.
 */
public class NOPSiftModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Create an instance of the class under test
        NOPSiftModelHandler handler = new NOPSiftModelHandler();

        // Access the protected method via reflection
        Method method = NOPSiftModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);

        // Invoke the method and capture the result
        @SuppressWarnings("unchecked")
        Class<SiftModel> result = (Class<SiftModel>) method.invoke(handler);

        // Verify that the returned class is exactly SiftModel.class
        assertEquals("The supported model class should be SiftModel.class",
                SiftModel.class, result);
    }
}
