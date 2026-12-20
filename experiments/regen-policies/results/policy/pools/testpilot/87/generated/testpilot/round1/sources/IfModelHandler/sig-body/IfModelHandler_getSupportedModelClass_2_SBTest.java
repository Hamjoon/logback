package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IfModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // IfModelHandler has a protected getSupportedModelClass() method.
        // Because this test resides in the same package, we can invoke it directly.
        IfModelHandler handler = new IfModelHandler();

        Class<?> supportedClass = handler.getSupportedModelClass();

        // Verify that the handler reports the correct model class.
        assertEquals("IfModelHandler should support IfModel.class", IfModel.class, supportedClass);
    }
}
