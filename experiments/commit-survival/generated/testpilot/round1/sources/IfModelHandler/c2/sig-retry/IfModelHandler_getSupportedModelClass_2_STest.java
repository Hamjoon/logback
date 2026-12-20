package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IfModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() {
        // IfModelHandler requires a Context instance; ContextBase is a simple concrete implementation.
        Context context = new ContextBase();
        IfModelHandler handler = new IfModelHandler(context);
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Verify that the supported model class is exactly IfModel.class
        assertEquals("IfModelHandler should support IfModel class", IfModel.class, supportedClass);
    }
}
