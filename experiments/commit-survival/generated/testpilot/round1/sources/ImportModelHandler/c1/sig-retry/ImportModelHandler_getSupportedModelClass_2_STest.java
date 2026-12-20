package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code getSupportedModelClass()} method of {@link ImportModelHandler}.
 */
public class ImportModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // ImportModelHandler requires a Context instance; ContextBase is a concrete implementation.
        ImportModelHandler handler = new ImportModelHandler(new ContextBase());

        // Access the protected method via reflection.
        Method method = ImportModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);

        // Invoke the method and verify the returned class.
        Class<?> result = (Class<?>) method.invoke(handler);
        assertEquals("The supported model class should be ImportModel.class",
                ImportModel.class, result);
    }
}
