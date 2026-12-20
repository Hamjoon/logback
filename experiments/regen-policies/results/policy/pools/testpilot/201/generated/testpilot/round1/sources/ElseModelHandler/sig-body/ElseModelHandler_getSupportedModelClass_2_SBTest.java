package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

public class ElseModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Arrange: create an instance of the handler (uses the default constructor)
        ElseModelHandler handler = new ElseModelHandler();

        // Act: invoke the protected getSupportedModelClass() via reflection
        Method method = ElseModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<ElseModel> result = (Class<ElseModel>) method.invoke(handler);

        // Assert: the method should return ElseModel.class
        assertEquals("ElseModelHandler#getSupportedModelClass() should return ElseModel.class",
                ElseModel.class, result);
    }
}
