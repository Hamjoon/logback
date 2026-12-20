package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.ParamModelHandler;
import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModelHandler_getSupportedModelClass_2_SBTest {

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create an instance of the handler under test.
        ParamModelHandler handler = new ParamModelHandler();

        // Act: invoke the protected method via reflection because it is not public.
        Class<?> resultClass = null;
        try {
            java.lang.reflect.Method method = ParamModelHandler.class
                    .getDeclaredMethod("getSupportedModelClass");
            method.setAccessible(true);
            resultClass = (Class<?>) method.invoke(handler);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        // Assert: the returned class must be ParamModel.class
        assertEquals("ParamModelHandler should support ParamModel class",
                ParamModel.class, resultClass);
    }
}
