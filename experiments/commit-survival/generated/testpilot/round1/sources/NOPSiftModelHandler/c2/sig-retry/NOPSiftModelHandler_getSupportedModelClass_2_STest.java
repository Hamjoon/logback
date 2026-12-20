package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class NOPSiftModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Arrange: create an instance of the class under test with a minimal Context
        NOPSiftModelHandler handler = new NOPSiftModelHandler(new ContextBase());

        // Act: use reflection to invoke the protected method
        Method getSupportedModelClass = NOPSiftModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        getSupportedModelClass.setAccessible(true);
        Class<?> result = (Class<?>) getSupportedModelClass.invoke(handler);

        // Assert: the returned class should be SiftModel.class
        assertNotNull("Returned class should not be null", result);
        assertEquals("Supported model class should be SiftModel", SiftModel.class, result);
        // Additionally verify that the result is assignable from SiftModel
        assertTrue("Result should be assignable from SiftModel",
                SiftModel.class.isAssignableFrom(result));
    }
}
