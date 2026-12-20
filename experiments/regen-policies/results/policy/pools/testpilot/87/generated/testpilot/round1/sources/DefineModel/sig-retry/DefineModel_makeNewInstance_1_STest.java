package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Test class for {@link DefineModel#makeNewInstance()}.
 * The method is {@code protected}, but because this test resides in the same package
 * we can invoke it via reflection.
 */
public class DefineModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a concrete instance of DefineModel.
        // DefineModel is a concrete class in Logback, so we can instantiate it directly.
        DefineModel original = new DefineModel();

        // Act: invoke the protected makeNewInstance() method via reflection.
        Method makeNewInstanceMethod = DefineModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(original);

        // Assert: the result should be a non‑null DefineModel and a distinct instance.
        assertNotNull("makeNewInstance() should not return null", result);
        assertTrue("Result should be an instance of DefineModel", result instanceof DefineModel);

        DefineModel newInstance = (DefineModel) result;
        assertNotSame("makeNewInstance() should return a new object, not the original", original, newInstance);
        assertEquals("Class of the new instance should be DefineModel", DefineModel.class, newInstance.getClass());

        // Optional sanity checks: newly created instance should have default (null) state.
        // These checks are defensive – they will succeed even if DefineModel adds more fields later.
        assertNull("Name should be null in a fresh instance", newInstance.getName());

        // The original test attempted to check a getValue() method that does not exist in this version
        // of DefineModel. If such a method is added in the future, the following line can be uncommented.
        // assertNull("Value should be null in a fresh instance", newInstance.getValue());
    }
}
