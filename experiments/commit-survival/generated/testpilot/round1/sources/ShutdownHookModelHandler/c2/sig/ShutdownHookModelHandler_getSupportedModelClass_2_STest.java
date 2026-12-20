// Use this package and copy the imports your test needs.
package ch.qos.logback.core.model.processor;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.model.processor.ShutdownHookModelHandler;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Method;

// ch.qos.logback.core.model.processor.ShutdownHookModelHandler
// protected Class<ShutdownHookModel> getSupportedModelClass()
public class ShutdownHookModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Arrange: create a mock Context required by the handler's constructor
        Context mockContext = Mockito.mock(Context.class);
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(mockContext);

        // Act: invoke the protected method via reflection
        Method getSupportedModelClassMethod = ShutdownHookModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        getSupportedModelClassMethod.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<ShutdownHookModel> result = (Class<ShutdownHookModel>) getSupportedModelClassMethod.invoke(handler);

        // Assert: the handler should report ShutdownHookModel.class as the supported model class
        assertEquals("Supported model class should be ShutdownHookModel", ShutdownHookModel.class, result);
    }
}
