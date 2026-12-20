package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

// ch.qos.logback.core.model.SerializeModelModel
// protected SerializeModelModel makeNewInstance()
public class SerializeModelModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Create an instance of the class under test
        SerializeModelModel original = new SerializeModelModel();

        // Access the protected makeNewInstance() method via reflection
        Method makeNewInstanceMethod = SerializeModelModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);

        // Invoke the method and capture the result
        SerializeModelModel newInstance = (SerializeModelModel) makeNewInstanceMethod.invoke(original);

        // Verify that a new, non‑null instance is returned
        assertNotNull("makeNewInstance should not return null", newInstance);
        assertNotSame("makeNewInstance should return a new instance", original, newInstance);
        assertEquals("Returned instance should be of type SerializeModelModel",
                SerializeModelModel.class, newInstance.getClass());
    }
}
