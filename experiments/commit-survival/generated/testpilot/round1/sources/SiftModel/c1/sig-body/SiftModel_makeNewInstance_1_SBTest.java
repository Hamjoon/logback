package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Test for {@link SiftModel#makeNewInstance()}.
 * The method is protected, therefore we access it via reflection.
 */
public class SiftModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a base instance of SiftModel
        SiftModel original = new SiftModel();

        // Act: invoke the protected makeNewInstance() method via reflection
        Method makeNewInstanceMethod = SiftModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(original);

        // Assert: the result should be a non‑null SiftModel, distinct from the original instance
        assertNotNull("makeNewInstance() must not return null", result);
        assertTrue("Result must be an instance of SiftModel", result instanceof SiftModel);
        SiftModel newInstance = (SiftModel) result;
        assertNotSame("makeNewInstance() must return a new object", original, newInstance);
        assertEquals("Returned object's class must be SiftModel", SiftModel.class, newInstance.getClass());
    }
}
