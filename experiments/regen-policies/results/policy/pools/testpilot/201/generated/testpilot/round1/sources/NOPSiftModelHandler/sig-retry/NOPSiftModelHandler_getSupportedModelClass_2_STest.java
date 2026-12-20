package ch.qos.logback.core.sift;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link NOPSiftModelHandler#getSupportedModelClass()}.
 */
public class NOPSiftModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // NOPSiftModelHandler requires a Context instance; use a simple ContextBase implementation.
        NOPSiftModelHandler handler = new NOPSiftModelHandler(new ContextBase());

        // Access the protected method via reflection.
        Method method = NOPSiftModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);

        // Invoke the method and capture the result.
        @SuppressWarnings("unchecked")
        Class<SiftModel> result = (Class<SiftModel>) method.invoke(handler);

        // Verify that the returned class is exactly SiftModel.class.
        assertEquals("The supported model class should be SiftModel.class",
                SiftModel.class, result);
    }
}
