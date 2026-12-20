package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Test for {@link NamedComponentModel#makeNewInstance()}.
 */
public class NamedComponentModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a model and give it a name so we can verify the new instance is fresh.
        NamedComponentModel original = new NamedComponentModel();
        original.setName("original");

        // Act: invoke the protected makeNewInstance() via reflection.
        Method makeNewInstance = NamedComponentModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstance.setAccessible(true);
        Object result = makeNewInstance.invoke(original);

        // Assert: a new, non‑null instance of the same runtime class is returned.
        assertNotNull("makeNewInstance() should not return null", result);
        assertTrue("Result should be a NamedComponentModel", result instanceof NamedComponentModel);
        assertNotSame("Result should be a different object than the original", original, result);

        NamedComponentModel newModel = (NamedComponentModel) result;

        // The new instance must not inherit the name of the original.
        assertNull("New instance should have a null name", newModel.getName());

        // The class of the new instance should match the class of the original (i.e., no subclass substitution).
        assertEquals("New instance should be of the same class as the original",
                original.getClass(), newModel.getClass());
    }
}
