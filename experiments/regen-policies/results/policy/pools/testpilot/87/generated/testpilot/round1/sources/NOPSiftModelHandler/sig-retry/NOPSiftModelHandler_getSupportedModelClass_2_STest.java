package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import org.mockito.Mockito;

public class NOPSiftModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Arrange: create a mock Context and an instance of the handler
        Context mockContext = Mockito.mock(Context.class);
        NOPSiftModelHandler handler = new NOPSiftModelHandler(mockContext);

        // Act: invoke the protected method via reflection
        Method getSupportedModelClassMethod = NOPSiftModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        getSupportedModelClassMethod.setAccessible(true);
        Class<?> supportedClass = (Class<?>) getSupportedModelClassMethod.invoke(handler);

        // Assert: the returned class should be SiftModel.class
        assertEquals("The supported model class should be SiftModel", SiftModel.class, supportedClass);
    }
}
