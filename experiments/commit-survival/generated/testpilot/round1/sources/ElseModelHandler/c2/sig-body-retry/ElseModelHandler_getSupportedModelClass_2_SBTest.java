package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

public class ElseModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Arrange: create a mock Context (required by the handler's constructor)
        Context mockContext = Mockito.mock(Context.class);
        ElseModelHandler handler = new ElseModelHandler(mockContext);

        // Act: invoke the protected getSupportedModelClass() via reflection
        Method method = ElseModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<ElseModel> result = (Class<ElseModel>) method.invoke(handler);

        // Assert: the method must return ElseModel.class
        assertEquals(ElseModel.class, result);
    }
}
