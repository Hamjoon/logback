package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class ElseModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a minimal Context implementation required by the handler
        Context context = new ContextBase();
        ElseModelHandler handler = new ElseModelHandler(context);

        // Act: retrieve the supported model class
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: it must be ElseModel.class
        assertEquals(ElseModel.class, supportedClass);
    }
}
