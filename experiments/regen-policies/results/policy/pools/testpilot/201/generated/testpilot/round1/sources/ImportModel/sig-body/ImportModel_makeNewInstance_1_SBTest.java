package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class ImportModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create an original ImportModel instance
        ImportModel original = new ImportModel();

        // Act: invoke the protected makeNewInstance() via reflection
        Method makeNewInstanceMethod = ImportModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(original);

        // Assert: the result should be a non‑null ImportModel and a different instance
        assertNotNull("makeNewInstance() should not return null", result);
        assertTrue("Result should be an instance of ImportModel", result instanceof ImportModel);
        ImportModel newInstance = (ImportModel) result;
        assertNotSame("makeNewInstance() should return a new instance, not the original", original, newInstance);
    }
}
