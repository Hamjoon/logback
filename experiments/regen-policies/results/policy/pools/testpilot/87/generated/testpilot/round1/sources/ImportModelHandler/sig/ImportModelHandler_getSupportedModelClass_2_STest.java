package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ImportModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Create a real‑method mock of ImportModelHandler so we can instantiate it even if it is abstract.
        ImportModelHandler handler = Mockito.mock(ImportModelHandler.class, Mockito.CALLS_REAL_METHODS);

        // Access the protected method via reflection.
        Method method = ImportModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        Class<?> result = (Class<?>) method.invoke(handler);

        // Verify that the returned class is exactly ImportModel.class
        assertEquals("ImportModelHandler should support ImportModel class", ImportModel.class, result);
    }
}
