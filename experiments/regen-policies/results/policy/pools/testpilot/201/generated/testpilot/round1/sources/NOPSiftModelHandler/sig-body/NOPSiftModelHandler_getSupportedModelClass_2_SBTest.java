package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.NOPSiftModelHandler;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

public class NOPSiftModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Arrange: create the handler instance
        NOPSiftModelHandler handler = new NOPSiftModelHandler();

        // Act: invoke the protected method via reflection
        Method getSupportedModelClassMethod = NOPSiftModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        getSupportedModelClassMethod.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<SiftModel> returnedClass = (Class<SiftModel>) getSupportedModelClassMethod.invoke(handler);

        // Assert: the method should return SiftModel.class
        assertEquals("The supported model class should be SiftModel.class",
                SiftModel.class, returnedClass);
    }
}
