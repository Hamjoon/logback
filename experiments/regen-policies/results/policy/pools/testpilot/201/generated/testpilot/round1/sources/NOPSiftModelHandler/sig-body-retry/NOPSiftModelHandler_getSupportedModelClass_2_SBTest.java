package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

public class NOPSiftModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Arrange: create a Context and the handler instance
        Context context = new ContextBase();
        NOPSiftModelHandler handler = new NOPSiftModelHandler(context);

        // Act: invoke the protected method via reflection
        Method getSupportedModelClassMethod = NOPSiftModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        getSupportedModelClassMethod.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<? extends SiftModel> returnedClass = (Class<? extends SiftModel>) getSupportedModelClassMethod.invoke(handler);

        // Assert: the method should return SiftModel.class
        assertEquals("The supported model class should be SiftModel.class",
                SiftModel.class, returnedClass);
    }
}
