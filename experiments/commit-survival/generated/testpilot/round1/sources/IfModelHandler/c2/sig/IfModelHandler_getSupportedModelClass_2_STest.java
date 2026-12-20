package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.model.processor.conditional.IfModelHandler;
import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IfModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // IfModelHandler is in the same package, so its protected method is accessible.
        IfModelHandler handler = new IfModelHandler();
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Verify that the supported model class is exactly IfModel.class
        assertEquals("IfModelHandler should support IfModel class", IfModel.class, supportedClass);
    }
}
