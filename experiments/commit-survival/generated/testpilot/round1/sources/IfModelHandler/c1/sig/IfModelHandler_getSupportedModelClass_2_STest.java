package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

public class IfModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Create an instance of the handler (the class is concrete in Logback)
        IfModelHandler handler = new IfModelHandler();

        // Access the protected method via reflection
        Method getSupportedModelClassMethod = IfModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        getSupportedModelClassMethod.setAccessible(true);

        // Invoke the method and verify the returned class
        Class<?> returnedClass = (Class<?>) getSupportedModelClassMethod.invoke(handler);
        assertEquals("The supported model class should be IfModel.class",
                IfModel.class, returnedClass);
    }
}
