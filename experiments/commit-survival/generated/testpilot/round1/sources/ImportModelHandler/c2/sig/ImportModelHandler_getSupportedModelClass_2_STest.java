package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class ImportModelHandler_getSupportedModelClass_2_STest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Arrange: create an instance of the class under test
        ImportModelHandler handler = new ImportModelHandler();

        // Act: access the protected method via reflection
        Method method = ImportModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<ImportModel> result = (Class<ImportModel>) method.invoke(handler);

        // Assert: the returned class should be ImportModel.class
        assertEquals("The supported model class should be ImportModel.class",
                     ImportModel.class, result);
    }
}
