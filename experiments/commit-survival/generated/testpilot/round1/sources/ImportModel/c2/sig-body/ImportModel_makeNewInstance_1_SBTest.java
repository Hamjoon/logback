package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Test for {@link ImportModel#makeNewInstance()}.
 * The method is protected, so we invoke it via reflection.
 */
public class ImportModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create an instance of ImportModel
        ImportModel original = new ImportModel();

        // Act: invoke the protected makeNewInstance() method via reflection
        Method makeNewInstanceMethod = ImportModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(original);

        // Assert: a new non‑null ImportModel instance is returned and it is not the same object
        assertNotNull("makeNewInstance() should not return null", result);
        assertTrue("Result should be an instance of ImportModel", result instanceof ImportModel);
        assertNotSame("Result should be a different instance from the original", original, result);
    }
}
