package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElseModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create the handler instance
        ElseModelHandler handler = new ElseModelHandler();

        // Act: retrieve the supported model class
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: it must be ElseModel.class
        assertEquals("ElseModelHandler should support ElseModel class", ElseModel.class, supportedClass);
    }
}
