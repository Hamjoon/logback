package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

public class ElseModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Create an instance of the handler (the default constructor is sufficient for this test)
        ElseModelHandler handler = new ElseModelHandler();

        // Access the protected method via reflection
        Method getSupportedModelClassMethod = ElseModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        getSupportedModelClassMethod.setAccessible(true);

        // Invoke the method and capture the result
        @SuppressWarnings("unchecked")
        Class<ElseModel> result = (Class<ElseModel>) getSupportedModelClassMethod.invoke(handler);

        // Verify that the returned class is exactly ElseModel.class
        assertEquals("ElseModelHandler should support ElseModel class", ElseModel.class, result);
    }
}
