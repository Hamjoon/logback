package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class SiftModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Arrange: create an instance of the class under test
        SiftModelHandler handler = new SiftModelHandler();

        // Act: use reflection to invoke the protected method
        Method getSupportedModelClassMethod = SiftModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        getSupportedModelClassMethod.setAccessible(true);
        Class<?> result = (Class<?>) getSupportedModelClassMethod.invoke(handler);

        // Assert: the method should return SiftModel.class
        assertEquals("The supported model class should be SiftModel.class",
                SiftModel.class, result);
        // Additionally, ensure the returned class is assignable to SiftModel
        assertTrue("Returned class must be assignable to SiftModel",
                SiftModel.class.isAssignableFrom(result));
    }
}
