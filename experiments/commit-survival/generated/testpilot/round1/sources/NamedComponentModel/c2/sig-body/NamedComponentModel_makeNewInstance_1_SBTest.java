package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

public class NamedComponentModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create an instance of the class under test
        NamedComponentModel original = new NamedComponentModel();

        // Act: invoke the protected makeNewInstance() method via reflection
        Method makeNewInstanceMethod = NamedComponentModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object newInstance = makeNewInstanceMethod.invoke(original);

        // Assert: verify that a new, non‑null NamedComponentModel instance is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertTrue("Returned object should be an instance of NamedComponentModel",
                newInstance instanceof NamedComponentModel);
        assertNotSame("Returned instance should be a different object than the original",
                original, newInstance);
    }
}
