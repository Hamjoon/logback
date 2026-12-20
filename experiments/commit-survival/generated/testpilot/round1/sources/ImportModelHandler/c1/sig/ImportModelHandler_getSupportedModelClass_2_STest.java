package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code getSupportedModelClass()} method of {@link ImportModelHandler}.
 */
public class ImportModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Create an instance of the class under test.
        // ImportModelHandler has a public no‑arg constructor in the Logback source.
        ImportModelHandler handler = new ImportModelHandler();

        // Access the protected method via reflection.
        Method method = ImportModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);

        // Invoke the method and verify the returned class.
        Class<?> result = (Class<?>) method.invoke(handler);
        assertEquals("The supported model class should be ImportModel.class", ImportModel.class, result);
    }
}
