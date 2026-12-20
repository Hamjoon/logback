package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

public class ElseModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Arrange: create a Context (required by ElseModelHandler's constructor)
        ContextBase context = new ContextBase();
        // Create the handler with the required Context argument
        ElseModelHandler handler = new ElseModelHandler(context);

        // Act: invoke the protected getSupportedModelClass() via reflection
        Method method = ElseModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<ElseModel> result = (Class<ElseModel>) method.invoke(handler);

        // Assert: the method should return ElseModel.class
        assertEquals(
                "ElseModelHandler#getSupportedModelClass() should return ElseModel.class",
                ElseModel.class,
                result
        );
    }
}
