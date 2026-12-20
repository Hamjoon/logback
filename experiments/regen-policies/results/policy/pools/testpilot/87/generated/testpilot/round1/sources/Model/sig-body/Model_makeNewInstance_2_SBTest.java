package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class Model_makeNewInstance_2_SBTest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a Model instance (the class is not abstract in this context)
        Model original = new Model();

        // Act: invoke the protected makeNewInstance() via reflection
        Method makeNewInstanceMethod = Model.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Model newInstance = (Model) makeNewInstanceMethod.invoke(original);

        // Assert: a new, non‑null Model instance is returned and it is not the same object
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a different instance", original, newInstance);
        assertEquals("Returned instance should be of type Model", Model.class, newInstance.getClass());
    }
}
